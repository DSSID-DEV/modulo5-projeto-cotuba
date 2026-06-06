package br.com.unipds.generate.documents;

import br.com.unipds.commandline.ExecutionParameters;

import java.io.FileNotFoundException;

public interface DocumentFile {

    public void generateFile(ExecutionParameters parameters) throws FileNotFoundException;

}
