import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class FinalPackage implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private byte[] digitalEnvelope; //전자봉투
	private byte[] encryptedDocument; //암호문서
	
	FinalPackage() {}
	FinalPackage(byte[] digitEnvel, byte[] encryDoc) {
		this.digitalEnvelope = digitEnvel;
		this.encryptedDocument = encryDoc;
	}
	public byte[] getDigitalEnvelope() {
		return digitalEnvelope;
	}
	public void setDigitalEnvelope(byte[] digitalEnvelope) {
		this.digitalEnvelope = digitalEnvelope;
	}
	public byte[] getEncryptedDocument() {
		return encryptedDocument;
	}
	public void setEncryptedDocument(byte[] encryptedDocument) {
		this.encryptedDocument = encryptedDocument;
	}
	
	public static FinalPackage readObject(String fname) {
		try (FileInputStream fis = new FileInputStream(fname)) {
			try (ObjectInputStream ois = new ObjectInputStream(fis)) {
				Object obj = ois.readObject();
				FinalPackage stu = (FinalPackage) obj;
				
				return stu;
			}
		} catch(ClassNotFoundException e) {
			e.printStackTrace();
			return null;
		} catch(IOException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public static boolean writeObject(String fname, FinalPackage s) {
		try(FileOutputStream fstream = new FileOutputStream(fname)) {
			try(ObjectOutputStream ostream = new ObjectOutputStream(fstream)) {
				ostream.writeObject(s);
				return true;
			}
		} catch(IOException e) {
			e.printStackTrace();
			return false;
		}
	}

}
