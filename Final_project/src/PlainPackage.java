import java.io.Serializable;
import java.security.PublicKey;

public class PlainPackage implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private byte[] plainTxt;
	private byte[] signature;
	private PublicKey publicKey;
	
	PlainPackage() {}
	PlainPackage(byte[] plainTxt, byte[] signature, PublicKey publicKey) {
		this.plainTxt = plainTxt;
		this.signature = signature;
		this.publicKey = publicKey;
	}
	
	public byte[] getPlainTxt() {
		return plainTxt;
	}
	public void setPlainTxt(byte[] plainTxt) {
		this.plainTxt = plainTxt;
	}
	public byte[] getSignature() {
		return signature;
	}
	public void setSignature(byte[] signature) {
		this.signature = signature;
	}
	public PublicKey getPublicKey() {
		return publicKey;
	}
	public void setPublicKey(PublicKey publicKey) {
		this.publicKey = publicKey;
	}
}
