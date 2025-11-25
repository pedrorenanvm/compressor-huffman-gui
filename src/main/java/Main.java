public class Main {
    public static void main(String[] args) {
        try {
            String arquivoOriginal = "teste.txt";
            String arquivoComprimido = "teste.huff";
            String arquivoRecuperado = "teste_recuperado.txt";

            System.out.println("Comprimindo...");
            HuffmanCompressor.compressFile(arquivoOriginal, arquivoComprimido);

            System.out.println("Descomprimindo...");
            HuffmanCompressor.decompressFile(arquivoComprimido, arquivoRecuperado);

            System.out.println("Pronto! Verifique se o 'teste_recuperado.txt' é igual ao original.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}