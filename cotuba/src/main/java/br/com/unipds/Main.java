package br.com.unipds;

import br.com.unipds.commandline.ReadCommandLine;
import br.com.unipds.generate.documents.DocumentFactory;

public class Main {

    void main(String[] args) {

        var parameters = ReadCommandLine.buildOptionsCommandLine(args);

        var document = DocumentFactory.create(parameters.getBookExtensionType());

        document.generateFile(parameters);

    }
}