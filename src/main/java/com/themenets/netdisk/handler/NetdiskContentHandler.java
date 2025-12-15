package com.themenets.netdisk.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.pf4j.Extension;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;
import run.halo.app.core.extension.content.Post;
import run.halo.app.extension.ReactiveExtensionClient;


import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 网盘链接内容处理器
 * 处理文章内容中的 [netdisk:id] 标签，将其替换为完整的网盘卡片 HTML
 *
 *
 * @author ThemeNets
 * @since 1.0.0
 */
@Slf4j
@Component
@Extension
public class NetdiskContentHandler {

    private static final Pattern NETDISK_PATTERN = Pattern.compile(
        "\\[netdisk:([a-zA-Z0-9-]+)\\]",
        Pattern.CASE_INSENSITIVE
    );

    private static final String METADATA_KEY = "plugin.netdisk.items";

    private final ReactiveExtensionClient client;
    private final ObjectMapper objectMapper;

    public NetdiskContentHandler(ReactiveExtensionClient client) {
        this.client = client;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 处理文章内容
     */
    @SuppressWarnings("unused")
    public Mono<?> handle(Object postContentObj) {
        try {
            // 使用反射获取内容
            java.lang.reflect.Method getContentMethod = postContentObj.getClass().getMethod("getContent");
            String content = (String) getContentMethod.invoke(postContentObj);
            
            if (!StringUtils.hasText(content)) {
                return Mono.just(postContentObj);
            }

            // 获取文章名称
            java.lang.reflect.Method getPostMethod = postContentObj.getClass().getMethod("getPost");
            Object postObj = getPostMethod.invoke(postContentObj);
            java.lang.reflect.Method getMetadataMethod = postObj.getClass().getMethod("getMetadata");
            Object metadataObj = getMetadataMethod.invoke(postObj);
            java.lang.reflect.Method getNameMethod = metadataObj.getClass().getMethod("getName");
            String postName = (String) getNameMethod.invoke(metadataObj);
            
            if (!StringUtils.hasText(postName)) {
                return Mono.just(postContentObj);
            }

            // 查找文章并获取 metadata
            return client.fetch(Post.class, postName)
                .map(post -> {
                    // 从 Post 的 metadata annotations 中获取数据
                    Map<String, String> annotations = post.getMetadata() != null 
                        ? post.getMetadata().getAnnotations() 
                        : null;
                    
                    String itemsJson = annotations != null ? annotations.get(METADATA_KEY) : null;
                    
                    if (!StringUtils.hasText(itemsJson)) {
                        return postContentObj;
                    }

                    try {
                        List<NetdiskItem> items = objectMapper.readValue(
                            itemsJson,
                            new TypeReference<List<NetdiskItem>>() {}
                        );

                        // 替换所有匹配的标签
                        String processedContent = replaceNetdiskTags(content, items);
                        
                        // 使用反射调用 setContent 方法
                        java.lang.reflect.Method setContentMethod = postContentObj.getClass()
                            .getMethod("setContent", String.class);
                        setContentMethod.invoke(postContentObj, processedContent);
                        
                    } catch (Exception e) {
                        log.error("Failed to parse netdisk items from metadata", e);
                    }

                    return postContentObj;
                })
                .cast(Object.class)
                .onErrorReturn(postContentObj)
                .defaultIfEmpty(postContentObj);
                
        } catch (Exception e) {
            log.error("Failed to handle post content", e);
            return Mono.just(postContentObj);
        }
    }

    /**
     * 替换内容中的网盘标签为 HTML
     */
    private String replaceNetdiskTags(String content, List<NetdiskItem> items) {
        Matcher matcher = NETDISK_PATTERN.matcher(content);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String id = matcher.group(1);
            NetdiskItem item = findItemById(items, id);

            if (item != null) {
                String html = generateNetdiskCard(item);
                matcher.appendReplacement(result, Matcher.quoteReplacement(html));
            } else {
                // 如果找不到对应的项，保留原标签
                matcher.appendReplacement(result, matcher.group(0));
            }
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 根据 ID 查找网盘项
     */
    private NetdiskItem findItemById(List<NetdiskItem> items, String id) {
        return items.stream()
            .filter(item -> id.equals(item.getId()))
            .findFirst()
            .orElse(null);
    }

    /**
     * 生成网盘卡片 HTML
     */
    private String generateNetdiskCard(NetdiskItem item) {
        String sourceIcon = getSourceIcon(item.getSource());
        String sourceLabel = getSourceLabel(item.getSource());
        
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"halo-netdisk-card\" data-netdisk-id=\"").append(item.getId()).append("\">");
        html.append("<div class=\"halo-netdisk-card-header\">");
        html.append("<div class=\"halo-netdisk-card-icon\">").append(sourceIcon).append("</div>");
        html.append("<div class=\"halo-netdisk-card-title\">").append(escapeHtml(item.getName())).append("</div>");
        html.append("<div class=\"halo-netdisk-card-source\">").append(escapeHtml(sourceLabel)).append("</div>");
        html.append("</div>");
        
        if (StringUtils.hasText(item.getDescription())) {
            html.append("<div class=\"halo-netdisk-card-description\">")
                .append(escapeHtml(item.getDescription()))
                .append("</div>");
        }
        
        html.append("<div class=\"halo-netdisk-card-footer\">");
        html.append("<a href=\"").append(escapeHtml(item.getLink()))
            .append("\" target=\"_blank\" rel=\"noopener noreferrer\" class=\"halo-netdisk-card-link\">")
            .append("直达链接")
            .append("</a>");
        
        if (StringUtils.hasText(item.getPassword())) {
            html.append("<button class=\"halo-netdisk-card-copy\" data-password=\"")
                .append(escapeHtml(item.getPassword()))
                .append("\" onclick=\"copyNetdiskPassword(this)\">")
                .append("复制提取码")
                .append("</button>");
        }
        
        html.append("</div>");
        html.append("</div>");
        
        return html.toString();
    }

    /**
     * 获取网盘类型图标（SVG）
     */
    private String getSourceIcon(String source) {
        return switch (source) {
            case "baidu" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#2932E1\"><path d=\"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z\"/></svg>";
            case "aliyun" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#FF6A00\"><path d=\"M12 2L2 7v10c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V7l-10-5z\"/></svg>";
            case "quark" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#52C41A\"><path d=\"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z\"/></svg>";
            case "lanzou" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#1890FF\"><path d=\"M12 2L2 7v10c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V7l-10-5z\"/></svg>";
            case "123pan" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#722ED1\"><path d=\"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z\"/></svg>";
            case "googledrive" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#4285F4\"><path d=\"M7.71 6.5L1.15 17h13.42l6.56-10.5H7.71zM12 2L2 7v10l10 5 10-5V7L12 2z\"/></svg>";
            case "dropbox" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#0061FF\"><path d=\"M6 2l6 6-6 6-6-6 6-6zm12 0l6 6-6 6-6-6 6-6zM6 14l6 6-6 6-6-6 6-6z\"/></svg>";
            case "onedrive" -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#0078D4\"><path d=\"M12.5 2C8.46 2 5.25 5.21 5.25 9.25c0 2.25.9 4.28 2.35 5.78L12.5 22l4.9-7.02c1.45-1.5 2.35-3.53 2.35-5.78C19.75 5.21 16.54 2 12.5 2z\"/></svg>";
            default -> "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"#666\"><path d=\"M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96zM14 13v4h-4v-4H7l5-5 5 5h-3z\"/></svg>";
        };
    }

    /**
     * 获取网盘类型标签
     */
    private String getSourceLabel(String source) {
        return switch (source) {
            case "baidu" -> "百度网盘";
            case "aliyun" -> "阿里云盘";
            case "quark" -> "夸克网盘";
            case "lanzou" -> "蓝奏云";
            case "123pan" -> "123云盘";
            case "googledrive" -> "Google Drive";
            case "dropbox" -> "Dropbox";
            case "onedrive" -> "OneDrive";
            default -> "其他网盘";
        };
    }

    /**
     * HTML 转义
     */
    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    /**
     * 网盘项数据模型
     */
    public static class NetdiskItem {
        private String id;
        private String source;
        private String name;
        private String link;
        private String password;
        private String description;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLink() {
            return link;
        }

        public void setLink(String link) {
            this.link = link;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}

