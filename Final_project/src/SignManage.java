import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class SignManage {
	private String signAlgorithm;
	private String keyAlgorithm;
	private byte[] signature;
	private PublicKey publicKey;
	private PrivateKey privateKey;
	
	SignManage() {}
	
	SignManage(String keyAlgorithm, String signAlgorithm) {
		this.keyAlgorithm = keyAlgorithm;
		this.signAlgorithm = signAlgorithm;
	}

	public String getSignAlgorithm() {
		return signAlgorithm;
	}

	public void setSignAlgorithm(String signAlgorithm) {
		this.signAlgorithm = signAlgorithm;
	}

	public String getKeyAlgorithm() {
		return keyAlgorithm;
	}

	public void setKeyAlgorithm(String keyAlgorithm) {
		this.keyAlgorithm = keyAlgorithm;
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

	public PrivateKey getPrivateKey() {
		return privateKey;
	}

	public void setPrivateKey(PrivateKey privateKey) {
		this.privateKey = privateKey;
	}
	
	public static void createSign(SignManage signInfo, PrivateKey priKey, byte[] data) throws Exception {
		Signature sig = Signature.getInstance(signInfo.getSignAlgorithm());
		sig.initSign(priKey);
		sig.update(data);
		byte[] signature = sig.sign();
		signInfo.setSignature(signature);
	}
	
	public static boolean verificSign(String algorithm, PublicKey usersPubKey, byte[] receivedHash, byte[] originTxt) throws Exception {
		Signature sig = Signature.getInstance(algorithm);
		sig.initVerify(usersPubKey);
		sig.update(originTxt);
		boolean rslt = sig.verify(receivedHash);
		
		return rslt;
	}
	public static byte[] createHash(byte[] data) throws Exception {
		MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
		messageDigest.update(data);
		return messageDigest.digest();
	}
}
