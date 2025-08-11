import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.security.Key;

import javax.crypto.KeyGenerator;

public class AESKeyManage {
	private String algorithm;
	private int length;
	private Key key;
	
	AESKeyManage() {}
	AESKeyManage(String algo, int length) {
		this.algorithm = algo;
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
	public Key getKey() {
		return key;
	}
	public void setKey(Key key) {
		this.key = key;
	}
	
	//대칭키 만들기
	public static void createAESKey(AESKeyManage key) throws Exception {
		KeyGenerator keyGen = KeyGenerator.getInstance(key.getAlgorithm());
		keyGen.init(key.getLength() * 8);
		Key secretKey = keyGen.generateKey();
		key.setKey(secretKey);
		System.out.println("[실행결과] 새로운 대칭 키가 생성되었습니다.");
	}

	//대칭키 저장하기
	public static void saveKey(AESKeyManage keyInfo, String fname) throws Exception {
		try(FileOutputStream fout = new FileOutputStream(fname);
				ObjectOutputStream oStream = new ObjectOutputStream(fout)) {
			oStream.writeObject(keyInfo.getKey());
			System.out.println("[실행결과] 대칭 키가 저장되었습니다.");
		}
	}
	
	//비대칭키 저장하기
	public static Key loadKey(String fname) throws Exception {
		try(FileInputStream fInput = new FileInputStream(fname);
				ObjectInputStream oInput = new ObjectInputStream(fInput)) {
			Object obj = oInput.readObject();
			Key key = (Key)obj;
			return key;
		}
	}
}
