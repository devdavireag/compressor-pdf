package com.pdf_compress.api_pdf.controller;

import com.pdf_compress.api_pdf.service.PdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    @Autowired
    private PdfService pdfService;

    @PostMapping(value = "/comprimir", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> comprimirPdf(@RequestParam("file") MultipartFile file) {
        try {
            byte[] pdfOtimizado = pdfService.comprimir(file);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "comprimido_" + file.getOriginalFilename());

            return new ResponseEntity<>(pdfOtimizado, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace(); // Isso vai cuspir o motivo do erro no terminal
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}