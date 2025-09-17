package com.example.ofdtopdf.config;

import jakarta.annotation.PostConstruct;
//import org.ofdrw.font.FontSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

//@Configuration
public class FontConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(FontConfiguration.class);

    @Value("${ofd.font.path:}")
    private String customFontPath;

    private static final String[] DEFAULT_FONTS = {
        "SimSun.ttf",     // 宋体
        "SimHei.ttf",     // 黑体
        "KaiTi.ttf"       // 楷体
    };

    @PostConstruct
    public void initializeFonts() {
        logger.info("开始初始化字体配置...");

        try {
            if (StringUtils.hasText(customFontPath)) {
                loadFontsFromPath(customFontPath);
            } else {
                //loadFontsFromClasspath();
            }
            logger.info("字体配置初始化完成");
        } catch (Exception e) {
            logger.warn("字体配置初始化失败，将使用系统默认字体: {}", e.getMessage());
        }
    }

    private void loadFontsFromPath(String fontPath) {
        Path fontDir = Paths.get(fontPath);
        if (!Files.exists(fontDir)) {
            logger.warn("指定的字体路径不存在: {}", fontPath);
            return;
        }

//        for (String fontName : DEFAULT_FONTS) {
//            Path fontFile = fontDir.resolve(fontName);
//            if (Files.exists(fontFile)) {
//                try {
//                    FontSet.addFont(fontFile);
//                    logger.info("成功加载字体: {}", fontFile);
//                } catch (Exception e) {
//                    logger.warn("加载字体失败 {}: {}", fontFile, e.getMessage());
//                }
//            }
//        }
    }

//    private void loadFontsFromClasspath() {
//        for (String fontName : DEFAULT_FONTS) {
//            try {
//                ClassPathResource fontResource = new ClassPathResource("fonts/" + fontName);
//                if (fontResource.exists()) {
//                    Path tempFont = createTempFontFile(fontResource, fontName);
//                    FontSet.addFont(tempFont);
//                    logger.info("成功从classpath加载字体: {}", fontName);
//                } else {
//                    logger.debug("classpath中未找到字体文件: {}", fontName);
//                }
//            } catch (Exception e) {
//                logger.warn("从classpath加载字体失败 {}: {}", fontName, e.getMessage());
//            }
//        }
//    }

    private Path createTempFontFile(ClassPathResource fontResource, String fontName) throws IOException {
        Path tempFont = Files.createTempFile("font_", "_" + fontName);
        tempFont.toFile().deleteOnExit();

        try (InputStream inputStream = fontResource.getInputStream()) {
            Files.copy(inputStream, tempFont, StandardCopyOption.REPLACE_EXISTING);
        }

        return tempFont;
    }
}