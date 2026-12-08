package wallet;

import java.io.*;

public class FileManager {
    private String fileName;

    public FileManager(String fileName) {
        this.fileName = fileName;
    }

    public boolean fileExists() {
        File file = new File(fileName);
        return file.exists();
    }

    public boolean save(WalletData data) {
        try(ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(fileName))) {
            output.writeObject(data);
            return true;
        } catch (IOException e) {
           return false;
        }
    }

    public WalletData load() {
        try(ObjectInputStream input = new ObjectInputStream(new FileInputStream(fileName))) {
            return (WalletData) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }

    }
}