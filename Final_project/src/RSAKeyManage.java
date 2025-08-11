import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

public class RSAKeyManage {
	private String algorithm;
	private int length;
	private PublicKey publicKey;
	private PrivateKey privateKey;

	RSAKeyManage() {}
	
	RSAKeyManage(String algorithm, int length) {
		this.algorithm = algorithm;
		this.length = length;
	}
	
	
	public String getAlgorithm() {
		return algorithm;
	}

	public void setAlgorithm(String algorithm) {
		this.algorithm = algorithm;
	}

	public int getLength() {
		return length;
	}

	public void setLength(int length) {
		this.length = length;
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

	//비대칭키 만들기
	public static void createKeys(RSAKeyManage km) throws Exception {
		KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance(km.getAlgorithm());
		keyPairGen.initialize(km.getLength());
		
		KeyPair keyPair = keyPairGen.generateKeyPair();
		PublicKey publicKey = keyPair.getPublic();
		PrivateKey privateKey = keyPair.getPrivate();
		
		km.setPublicKey(publicKey);
		km.setPrivateKey(privateKey);
		System.out.println("[실행결과] 새로운 비대칭 키가 생성되었습니다.");
	}
	
	//비대칭키 저장하기
	public static void saveKeys(String pubFname, String priFname, RSAKeyManage keyInfo) throws Exception {
		try(FileOutputStream pubFOut = new FileOutputStream(pubFname);
				ObjectOutputStream obFOut = new ObjectOutputStream(pubFOut)) {
			obFOut.writeObject(keyInfo.getPublicKey());
		}
		
		try(FileOutputStream priFOut = new FileOutputStream(priFname);
				ObjectOutputStream objOut = new ObjectOutputStream(priFOut)) {
			objOut.writeObject(keyInfo.getPrivateKey());
		}
		System.out.println("[실행결과] 비대칭 키가 파일에 저장되었습니다.");
	}
	
	public static PublicKey loadPublicKey(String fname) throws Exception {
		try(FileInputStream fin = new FileInputStream(fname);
				ObjectInputStream oin = new ObjectInputStream(fin)) {
			Object obj = oin.readObject();
			PublicKey pub = (PublicKey) obj;
			return pub;
		}
	}
	
	public static PrivateKey loadPrivateKey(String fname) throws Exception {
		try(FileInputStream fin = new FileInputStream(fname);
				ObjectInputStream oin = new ObjectInputStream(fin)) {
			Object obj = oin.readObject();
			PrivateKey pri = (PrivateKey) obj;
			return pri;
		}
	}

}
