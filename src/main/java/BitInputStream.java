import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class BitInputStream implements AutoCloseable {
    private InputStream input;
    private int currentByte;
    private int numBitsRemaining;

    public BitInputStream(String filePath) throws IOException {
        this.input = new FileInputStream(filePath);
        this.currentByte = 0;
        this.numBitsRemaining = 0;
    }

    public int read() throws IOException {
        if (currentByte == -1) {
            return -1;
        }

        if (numBitsRemaining == 0) {
            currentByte = input.read();
            if (currentByte == -1) {
                return -1; // Fim do arquivo (EOF)
            }
            numBitsRemaining = 8;
        }

        numBitsRemaining--;

        return (currentByte >>> numBitsRemaining) & 1;
    }

    public int readInt() throws IOException {
        int b1 = input.read();
        int b2 = input.read();
        int b3 = input.read();
        int b4 = input.read();

        return ((b1 & 0xFF) << 24) |
                ((b2 & 0xFF) << 16) |
                ((b3 & 0xFF) << 8) |
                (b4 & 0xFF);
    }

    @Override
    public void close() throws IOException {
        input.close();
    }
}