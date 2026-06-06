package br.com.unipds.generate.documents;


import br.com.unipds.commandline.ExecutionParameters;
import br.com.unipds.generate.utils.DocumentUtils;
import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.GuideReference;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubWriter;
import nl.siegmann.epublib.service.MediatypeService;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;

import static br.com.unipds.generate.utils.DocumentUtils.buildHtmlToEpub;
import static br.com.unipds.generate.utils.DocumentUtils.renderToHtml;

public class EpubFile implements DocumentFile {

    @Override
    public void generateFile(ExecutionParameters parameters) throws FileNotFoundException {

        var book = bookAssembly(parameters);

        var outputFile = parameters.getOutputFile();

        var epubWriter = new EpubWriter();

        try {
            epubWriter.write(book, Files.newOutputStream(outputFile));
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao criar arquivo EPUB: " + outputFile.toAbsolutePath(), ex);
        }
        IO.println("Arquivo gerado com sucesso: " + outputFile);
    }


    public Book bookAssembly(ExecutionParameters parameters) throws FileNotFoundException {

        var epub = new Book();

        epub.getMetadata().addTitle("How to generate an epub file.");
        epub.getMetadata().addAuthor(new Author("Demétrio Santana"));

        boolean[] isFirstChapter = {true};
        var filesMD = DocumentUtils.findAllFileMD(parameters.getDosMDDirectory());

        if (filesMD.isEmpty()) {
            throw new FileNotFoundException("Não foram encontrados capítulos (arquivos .md) no diretório: " + parameters.getDosMDDirectory().toAbsolutePath().toString());
        }

            filesMD.forEach(fileMD -> {
               try {
                    var html = renderToHtml(fileMD);
                    buildHtmlToEpub(html);
                    var chapter = new Resource(html.getBytes(), MediatypeService.XHTML);
                    epub.addSection("Chapter", chapter);

                    if (isFirstChapter[0]) {
                        epub.getGuide().addReference(new GuideReference(chapter, "text", "Start Reading"));
                        isFirstChapter[0] = false;
                    }

                } catch (Exception ex) {
                    throw new IllegalStateException("Erro ao renderizar para HTML o arquivo " + fileMD, ex);
                }
            });
        return epub;
    }
}
