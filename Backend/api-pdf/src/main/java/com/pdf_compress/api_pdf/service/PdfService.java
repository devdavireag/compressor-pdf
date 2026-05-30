package com.pdf_compress.api_pdf.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PdfService {

    public byte[] comprimir(MultipartFile arquivoOriginal) throws IOException {
        // 1. Cria arquivos temporários no sistema para o Ghostscript trabalhar
        Path tempIn = Files.createTempFile("entrada_", ".pdf");
        Path tempOut = Files.createTempFile("saida_", ".pdf");

        try {
            // 2. Salva o PDF original recebido pela API no disco
            arquivoOriginal.transferTo(tempIn.toFile());

            // 3. Verifica qual é o sistema operacional (Windows usa gswin64c, Linux usa gs)
            String os = System.getProperty("os.name").toLowerCase();
            String gsCommand = os.contains("win") ? "gswin64c.exe" : "gs";

            // 4. Monta o comando de compressão
            String[] comando = {
                    gsCommand,
                    "-sDEVICE=pdfwrite",
                    "-dCompatibilityLevel=1.4",
                    "-dPDFSETTINGS=/ebook", // Aqui está o segredo: /ebook reduz imagens para 150dpi
                    "-dNOPAUSE",
                    "-dQUIET",
                    "-dBATCH",
                    "-sOutputFile=" + tempOut.toAbsolutePath().toString(),
                    tempIn.toAbsolutePath().toString()
            };

            // 5. Manda o sistema operacional executar o comando
            ProcessBuilder pb = new ProcessBuilder(comando);
            Process processo = pb.start();
            int exitCode = processo.waitFor();

            if (exitCode != 0) {
                throw new IOException("O Ghostscript falhou ao comprimir o arquivo. Código: " + exitCode);
            }

            // 6. Lê o arquivo esmagado e devolve como bytes
            return Files.readAllBytes(tempOut);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Processo de compressão interrompido", e);
        } finally {
            // 7. Limpa os arquivos temporários do HD para não lotar o servidor
            Files.deleteIfExists(tempIn);
            Files.deleteIfExists(tempOut);
        }
    }
}