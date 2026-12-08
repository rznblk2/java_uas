package com.budiluhur.tokogame.controller;

import com.budiluhur.tokogame.service.ReturnClaimService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Locale;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/returns/media")
public class ReturnMediaController {

    private final ReturnClaimService returnClaimService;

    public ReturnMediaController(ReturnClaimService returnClaimService) {
        this.returnClaimService = returnClaimService;
    }

    @GetMapping("/{fileName:.+}")
    public ResponseEntity<byte[]> streamMedia(
            @PathVariable String fileName,
            @RequestHeader(value = "Range", required = false) String rangeHeader) throws IOException {

        if (fileName.contains("..")) {
            return ResponseEntity.badRequest().build();
        }
        File file = new File(returnClaimService.getUploadDirectory(), new File(fileName).getName());
        if (!file.isFile()) {
            return ResponseEntity.notFound().build();
        }

        long fileLen = file.length();
        String mime = resolveMime(fileName);

        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] parts = rangeHeader.substring(6).split("-");
            long start = parseLong(parts[0], 0);
            long end = (parts.length > 1 && !parts[1].isBlank()) ? parseLong(parts[1], fileLen - 1) : fileLen - 1;
            if (start < 0 || start >= fileLen || end < start) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                        .header(HttpHeaders.CONTENT_RANGE, "bytes */" + fileLen)
                        .build();
            }
            end = Math.min(end, fileLen - 1);
            int sliceLen = (int) (end - start + 1);
            byte[] slice = readSlice(file, start, sliceLen);

            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .header(HttpHeaders.CONTENT_TYPE, mime)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileLen)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(sliceLen))
                    .body(slice);
        }

        byte[] full = readSlice(file, 0, (int) fileLen);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mime)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileLen))
                .body(full);
    }

    private byte[] readSlice(File file, long start, int length) throws IOException {
        byte[] data = new byte[length];
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            raf.seek(start);
            raf.readFully(data);
        }
        return data;
    }

    private long parseLong(String s, long fallback) {
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private String resolveMime(String fileName) {
        String low = fileName.toLowerCase(Locale.ROOT);
        if (low.endsWith(".png")) return "image/png";
        if (low.endsWith(".webp")) return "image/webp";
        if (low.endsWith(".gif")) return "image/gif";
        if (low.endsWith(".mp4")) return "video/mp4";
        if (low.endsWith(".webm")) return "video/webm";
        if (low.endsWith(".mov")) return "video/quicktime";
        if (low.endsWith(".ogg")) return "video/ogg";
        return "image/jpeg";
    }
}
