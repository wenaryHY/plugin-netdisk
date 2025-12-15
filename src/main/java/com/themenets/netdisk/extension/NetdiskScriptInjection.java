package com.themenets.netdisk.extension;

import org.pf4j.Extension;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.ITemplateContext;
import org.thymeleaf.model.IModel;
import org.thymeleaf.processor.element.IElementModelStructureHandler;
import reactor.core.publisher.Mono;
import run.halo.app.theme.dialect.TemplateHeadProcessor;

/**
 * 网盘插件脚本注入器
 * 在主题页面头部注入 CSS 和 JS 文件
 *
 * @author ThemeNets
 * @since 1.0.0
 */
@Component
@Extension
public class NetdiskScriptInjection implements TemplateHeadProcessor {

    @Override
    public Mono<Void> process(
        ITemplateContext context,
        IModel model,
        IElementModelStructureHandler structureHandler
    ) {
        // 在 head 标签末尾注入 CSS 和 JS
        String cssLink = "<link rel=\"stylesheet\" href=\"/plugins/netdisk/netdisk.css\">";
        String jsScript = "<script src=\"/plugins/netdisk/netdisk.js\"></script>";
        
        // 在 head 标签结束前插入（在 </head> 之前）
        int insertPosition = model.size() - 1;
        if (insertPosition > 0) {
            model.insert(insertPosition, context.getModelFactory().createText(cssLink + "\n" + jsScript + "\n"));
        }
        
        return Mono.empty();
    }
}

