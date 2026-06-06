package br.com.unipds;

import br.com.unipds.commandline.ReadCommandLine;
import br.com.unipds.generate.documents.DocumentFactory;

import java.io.FileNotFoundException;

public class Main {

    void main(String[] args) throws FileNotFoundException {

        var parameters = ReadCommandLine.buildOptionsCommandLine(args);

        var document = DocumentFactory.create(parameters.getBookExtensionType());

        document.generateFile(parameters);

    }
}