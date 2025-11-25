import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class HuffmanCompressor {

    public static HuffmanResult compress(byte[] data) {
        int[] frequency = new int[256];
        for (byte b : data) {
            frequency[b & 0xFF]++;
        }

        HuffmanTree root = buildTree(frequency);

        Map<Byte, String> localCodeTable = new HashMap<>();
        generateCodes(root, "", localCodeTable);

        StringBuilder encodedString = new StringBuilder();
        for (byte b : data) {
            encodedString.append(localCodeTable.get(b));
        }

        return new HuffmanResult(encodedString.toString(), root);
    }

    public static void compressFile(String inputFile, String outputFile) throws IOException {
        byte[] data = Files.readAllBytes(new File(inputFile).toPath());

        int[] frequency = new int[256];
        for (byte b : data) {
            frequency[b & 0xFF]++;
        }

        HuffmanTree root = buildTree(frequency);

        Map<Byte, String> codeTable = new HashMap<>();
        generateCodes(root, "", codeTable);

        try (BitOutputStream bitOut = new BitOutputStream(outputFile)) {

            for (int freq : frequency) {
                bitOut.writeInt(freq);
            }

            for (byte b : data) {
                String code = codeTable.get(b);
                bitOut.write(code);
            }
        }
        System.out.println("Arquivo comprimido com sucesso: " + outputFile);
    }

    public static void decompressFile(String inputFile, String outputFile) throws IOException {
        try (BitInputStream bitIn = new BitInputStream(inputFile);
             FileOutputStream fileOut = new FileOutputStream(outputFile)) {

            int[] frequency = new int[256];
            int totalCharacters = 0;

            for (int i = 0; i < 256; i++) {
                frequency[i] = bitIn.readInt();
                totalCharacters += frequency[i];
            }

            HuffmanTree root = buildTree(frequency);

            HuffmanTree currentNode = root;

            int charsDecoded = 0;

            while (charsDecoded < totalCharacters) {
                int bit = bitIn.read();
                if (bit == -1) break;

                if (currentNode instanceof HuffmanNode) {
                    HuffmanNode node = (HuffmanNode) currentNode;
                    if (bit == 0) {
                        currentNode = node.left;
                    } else {
                        currentNode = node.right;
                    }
                }

                if (currentNode instanceof HuffmanLeaf) {
                    HuffmanLeaf leaf = (HuffmanLeaf) currentNode;
                    fileOut.write(leaf.value);

                    currentNode = root;
                    charsDecoded++;
                }
            }
        }
        System.out.println("Arquivo descomprimido com sucesso: " + outputFile);
    }

    private static HuffmanTree buildTree(int[] charFrequency) {
        MinHeap<HuffmanTree> trees = new MinHeap<>();

        for (int i = 0; i < charFrequency.length; i++) {
            if (charFrequency[i] > 0) {
                trees.add(new HuffmanLeaf(charFrequency[i], (byte) i));
            }
        }

        while (trees.size() > 1) {
            HuffmanTree a = trees.poll();
            HuffmanTree b = trees.poll();
            trees.add(new HuffmanNode(a, b));
        }

        return trees.poll();
    }

    private static void generateCodes(HuffmanTree node, String code, Map<Byte, String> map) {
        if (node instanceof HuffmanLeaf) {
            HuffmanLeaf leaf = (HuffmanLeaf) node;
            map.put(leaf.value, code);
        } else if (node instanceof HuffmanNode) {
            HuffmanNode innerNode = (HuffmanNode) node;
            generateCodes(innerNode.left, code + "0", map);
            generateCodes(innerNode.right, code + "1", map);
        }
    }

    public static class HuffmanResult {
        public String encodedData;
        public HuffmanTree root;

        public HuffmanResult(String encodedData, HuffmanTree root) {
            this.encodedData = encodedData;
            this.root = root;
        }
    }
}