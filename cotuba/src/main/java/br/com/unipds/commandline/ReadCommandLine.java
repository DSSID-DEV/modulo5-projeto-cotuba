package br.com.unipds.commandline;

import br.com.unipds.generate.enums.BookExtensionType;
import org.apache.commons.cli.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

import static br.com.unipds.generate.utils.DocumentUtils.verifyDirecotry;


public class ReadCommandLine {

    public static ExecutionParameters buildOptionsCommandLine(String[] args) {
        var options = createOptions();

        CommandLineParser cmdParser = new DefaultParser();
        var helpFormatter = new HelpFormatter();
        CommandLine cmd = null;
        try {
            cmd = cmdParser.parse(options, args);
        } catch (ParseException e) {
            System.err.println(e.getMessage());
            helpFormatter.printHelp("cotuba", options);
            throw new IllegalArgumentException("Argumentos inválidos!");
        }

        try {
            var nameOfTheMDDirectory = cmd.getOptionValue("dir");

            Path dosMDDirectory = Paths.get(nameOfTheMDDirectory);

            verifyDirecotry(dosMDDirectory);

            var bookExtensionType = BookExtensionType.from(cmd.getOptionValue("format"));

            var ebookOutputFileName = cmd.getOptionValue("output");

            var outputFile = (ebookOutputFileName != null && !ebookOutputFileName.isBlank()) ? Paths.get(ebookOutputFileName) :
                    Paths.get("book." + bookExtensionType.getName());

            if (Files.isDirectory(outputFile)) {
                Files.walk(outputFile).sorted(Comparator.reverseOrder())
                        .map(Path::toFile).forEach(File::delete);
            } else {
                Files.deleteIfExists(outputFile);
            }

            var verboseMode = cmd.hasOption("verbose");

            return new ExecutionParameters(dosMDDirectory, bookExtensionType.getName(), outputFile, verboseMode);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    private static Options createOptions() {
        var options = new Options();

        var opcaoDeDiretorioDosMD = new Option("d", "dir", true,
                "Diretório que contém os arquivos md. Default: diretório atual.");
        options.addOption(opcaoDeDiretorioDosMD);

        var opcaoDeFormatoDoEbook = new Option("f", "format", true,
                "Formato de saída do ebook. Pode ser: pdf ou epub. Default: pdf");
        options.addOption(opcaoDeFormatoDoEbook);

        var opcaoDeArquivoDeSaida = new Option("o", "output", true,
                "Arquivo de saída do ebook. Default: book.{formato}.");
        options.addOption(opcaoDeArquivoDeSaida);

        var opcaoModoVerboso = new Option("v", "verbose", false,
                "Habilita modo verboso.");
        options.addOption(opcaoModoVerboso);

        return options;
    }
}
