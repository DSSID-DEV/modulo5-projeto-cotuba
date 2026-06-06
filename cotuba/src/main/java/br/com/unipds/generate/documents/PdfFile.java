package br.com.unipds.generate.documents;

import br.com.unipds.commandline.ExecutionParameters;
import br.com.unipds.generate.utils.DocumentUtils;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfOutline;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.navigation.PdfExplicitDestination;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.IBlockElement;
import com.itextpdf.layout.element.IElement;
import com.itextpdf.layout.properties.AreaBreakType;

import java.io.FileNotFoundException;
import java.nio.file.Files;

import static br.com.unipds.generate.utils.DocumentUtils.renderToHtml;

public class PdfFile implements DocumentFile {

    @Override
    public void generateFile(ExecutionParameters parameters) throws FileNotFoundException {

        var mdFiles = DocumentUtils.findAllFileMD(parameters.getDosMDDirectory());

        var diretory = parameters.getDosMDDirectory().toAbsolutePath().toString();

        if (mdFiles.isEmpty()) {
            throw new FileNotFoundException("Não foram encontrados capítulos (arquivos .md) no diretório: " + diretory);
        }

        try (var writer = new PdfWriter(Files.newOutputStream(parameters.getOutputFile()));
             var pdf = new PdfDocument(writer);
             var pdfDocument = new Document(pdf)) {

            pdf.getDocumentInfo().setTitle("How to generate an pdf file.");
            pdf.getDocumentInfo().setAuthor("Demétrio Santana");

            mdFiles.forEach(mdFile -> {
                try {
                    String html = renderToHtml(mdFile);

                    var convertToElements = HtmlConverter.convertToElements(html);

                    if (pdf.getNumberOfPages() == 0) {
                        pdf.addNewPage();
                    }
                    PdfOutline rootOutline = pdf.getOutlines(false);
                    if (rootOutline == null) {
                        pdf.initializeOutlines();
                        rootOutline = pdf.getOutlines(false);
                    }

                    PdfOutline chapterOutline = rootOutline.addOutline("Capítulo");
                    chapterOutline.addDestination(PdfExplicitDestination.createFit(pdf.getLastPage()));

                    for (IElement element : convertToElements) {
                        pdfDocument.add((IBlockElement) element);
                    }
                    pdfDocument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

                } catch (Exception ex) {
                    throw new IllegalStateException("Erro ao renderizar para HTML o arquivo " + mdFile, ex);
                }

            });
        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao gerar PDF: " + parameters.getOutputFile().toAbsolutePath(), ex);
        }
    }
}
