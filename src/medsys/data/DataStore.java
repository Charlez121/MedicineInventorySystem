package medsys.data;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * FILE HANDLING: saves and loads the whole PharmacyData object using
 * Java serialization, so records are kept after the program is closed.
 */
public class DataStore {

    private final File file;

    public DataStore(String filePath) {
        this.file = new File(filePath);
    }

    public boolean exists() {
        return file.exists();
    }

    public String getPath() {
        return file.getAbsolutePath();
    }

    public PharmacyData load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            return (PharmacyData) in.readObject();
        }
    }

    public void save(PharmacyData data) throws IOException {
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new IOException("Cannot create folder " + folder);
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            out.writeObject(data);
        }
    }
}
