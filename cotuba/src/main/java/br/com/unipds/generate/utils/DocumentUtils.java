package br.com.unipds.generate.utils;

import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class DocumentUtils {

    public static List<Path> findAllFileMD(Path dosDirectory) {

        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:**/*.md");

        try (Stream<Path> streamMDs = Files.list(dosDirectory)) {

           return streamMDs.filter(matcher::matches).sorted().toList();

        } catch (IOException ex) {
            throw new IllegalStateException("Erro tentando encontrar arquivos .md em " + dosDirectory.toAbsolutePath(), ex);
        }
    }

    public static void verifyDirecotry(Path dosMDDirectory) {
        if (dosMDDirectory != null) {
            if (!Files.isDirectory(dosMDDirectory)) {
                throw new IllegalArgumentException(dosMDDirectory.getFileName() + " não é um diretório.");
            }
        } else {
            Path currencyDirectory = Paths.get("");
            dosMDDirectory = currencyDirectory;
        }
    }

    public static String renderToHtml(Path file) {
        var document = buildNodeDocument(file);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }

    public static Node buildNodeDocument(Path file) {
        var parser = Parser.builder().build();
        Node document = null;
        try {
            document = parser.parseReader(Files.newBufferedReader(file));
            document.accept(new AbstractVisitor() {
                @Override
                public void visit(Heading heading) {
                    if (heading.getLevel() == 1) {
                        String chapterTitle = ((Text) heading.getFirstChild()).getLiteral();
                    } else if (heading.getLevel() == 2) {
                    } else if (heading.getLevel() == 3) {
                    }
                }
            });
        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao fazer parse do arquivo " + file, ex);
        }
        return document;
    }

    public static void buildHtmlToEpub(String html) {
        html = """
              <html xmlns="http://www.w3.org/1999/xhtml">
                <head>
                  <title>Capítulo</title>
                </head>
                <body>
                  %s
                </body>
              </html>
            """.formatted(html);
    }
}
