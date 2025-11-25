import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class BitOutputStream implements AutoCloseable {
    private OutputStream output;
    private int currentByte;
    private int numBitsFilled;

    public BitOutputStream(String filePath) throws IOException {
        this.output = new FileOutputStream(filePath);
        this.currentByte = 0;
        this.numBitsFilled = 0;
    }

    public void write(int bit) throws IOException {
        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("O argumento deve ser 0 ou 1");
        }

        currentByte = (currentByte << 1) | bit;
        numBitsFilled++;

        if (numBitsFilled == 8) {
            output.write(currentByte);
            numBitsFilled = 0;
            currentByte = 0;
        }
    }

    public void write(String bits) throws IOException {
        for (char c : bits.toCharArray()) {
            if (c == '0') write(0);
            else if (c == '1') write(1);
            else throw new IllegalArgumentException("String deve conter apenas 0 ou 1");
        }
    }

    public void writeInt(int value) throws IOException {
        output.write((value >>> 24) & 0xFF);
        output.write((value >>> 16) & 0xFF);
        output.write((value >>> 8) & 0xFF);
        output.write(value & 0xFF);
    }

    @Override
    public void close() throws IOException {
        if (numBitsFilled > 0) {
            int bitsToShift = 8 - numBitsFilled;
            currentByte = currentByte << bitsToShift;
            output.write(currentByte);
        }
        output.close();
    }
}