package br.com.unipds.generate.documents;


import br.com.unipds.commandline.ExecutionParameters;
import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.GuideReference;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubWriter;
import nl.siegmann.epublib.service.MediatypeService;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.stream.Stream;

import static br.com.unipds.generate.utils.DocumentUtils.buildHtmlToEpub;
import static br.com.unipds.generate.utils.DocumentUtils.renderToHtml;

public class EpubFile implements DocumentFile {

    @Override
    public void generateFile(ExecutionParameters parameters) {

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


    public Book bookAssembly(ExecutionParameters parameters) {

        var epub = new Book();

        epub.getMetadata().addTitle("How to generate an epub file.");
        epub.getMetadata().addAuthor(new Author("Demétrio Santana"));

        boolean[] isFirstChapter = {true};

        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:**/*.md");
        try (Stream<Path> streamMDs = Files.list(parameters.getDosMDDirectory())) {
            var filesMD = streamMDs.filter(matcher::matches).sorted().toList();

            if (filesMD.isEmpty()) {
                throw new IllegalStateException("Não foram encontrados capítulos (arquivos .md) no diretório: " + parameters.getDosMDDirectory().toAbsolutePath());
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
        } catch (IOException ex) {
            throw new IllegalStateException("Erro tentando encontrar arquivos .md em " + parameters.getDosMDDirectory().toAbsolutePath(), ex);
        }
        return epub;
    }

}
