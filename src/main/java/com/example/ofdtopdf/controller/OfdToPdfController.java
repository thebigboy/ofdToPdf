package com.example.ofdtopdf.controller;

import com.example.ofdtopdf.config.FontConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ofdrw.converter.ConvertHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/api/convert")
@Tag(name = "OFD转PDF接口", description = "OFD格式文件转换为PDF格式的接口")
public class OfdToPdfController {

//    @Autowired
//    private FontConfiguration fontConfiguration;

    @PostMapping(value = "/ofd-to-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(
        summary = "OFD文件转PDF",
        description = "接收OFD格式文件，转换为PDF格式并以流的形式返回"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "转换成功，返回PDF文件流",
            content = @Content(
                mediaType = MediaType.APPLICATION_PDF_VALUE,
                schema = @Schema(type = "string", format = "binary")
            )
        ),
        @ApiResponse(responseCode = "400", description = "请求参数错误或文件格式不支持"),
        @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public ResponseEntity<Resource> convertOfdToPdf(
            @Parameter(
                description = "要转换的OFD文件",
                required = true,
                content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
            )
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".ofd")) {
            return ResponseEntity.badRequest().build();
        }

        Path tempOfdFile = null;
        Path tempPdfFile = null;

        try {
            tempOfdFile = Files.createTempFile("input", ".ofd");
            tempPdfFile = Files.createTempFile("output", ".pdf");

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, tempOfdFile, StandardCopyOption.REPLACE_EXISTING);
            }

            ConvertHelper.ofd2pdf(tempOfdFile, tempPdfFile);

            byte[] pdfBytes = Files.readAllBytes(tempPdfFile);
            ByteArrayResource resource = new ByteArrayResource(pdfBytes);

            String pdfFilename = originalFilename.replaceAll("(?i)\\.ofd$", ".pdf");

            String encodedFilename = URLEncoder.encode(pdfFilename, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            String asciiFilename = pdfFilename.replaceAll("[^\\x00-\\x7F]", "_");

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + asciiFilename + "\"; filename*=UTF-8''" + encodedFilename);
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfBytes.length)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        } finally {
            try {
                if (tempOfdFile != null && Files.exists(tempOfdFile)) {
                    Files.deleteIfExists(tempOfdFile);
                }
                if (tempPdfFile != null && Files.exists(tempPdfFile)) {
                    Files.deleteIfExists(tempPdfFile);
                }
            } catch (IOException e) {
                // Log error but don't throw
            }
        }
    }

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    @ApiResponse(responseCode = "200", description = "服务正常")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OFD to PDF conversion service is running,service create by Kerwin.");
    }
}