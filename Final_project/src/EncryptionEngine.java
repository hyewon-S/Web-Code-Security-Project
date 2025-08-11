import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.security.Key;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionEngine {
	//암호문과 전자봉투 만들기
	public static void createEncryptedTxt (byte[] plainTxt) throws Exception{
		//키를 가지고 옴
		Scanner sc = new Scanner(System.in);
		System.out.println("\n[요청사항] 전자서명 생성을 위한 대칭키 생성 또는 로드 메뉴를 선택하세요.");
		System.out.print("1. 새로운 비대칭 키 생성 / 2. 파일에서 로드: ");
		
		RSAKeyManage rsaKey = new RSAKeyManage("RSA", 1024);
		{
		int menu = sc.nextInt();
		
		if(menu == 1) {
			RSAKeyManage.createKeys(rsaKey);
	
			System.out.print("공개키를 저장할 파일 이름: ");
			String pubKeyFname = sc.next();
			System.out.print("사설키를 저장할 파일 이름: ");
			String priKeyFname = sc.next();
			RSAKeyManage.saveKeys(pubKeyFname, priKeyFname, rsaKey);
		}
		else if (menu == 2) {
			boolean success = false;
			while(!success) {
				try {
					System.out.print("공개키를 저장한 파일 이름: ");
					String pubKeyFname = sc.next();
					rsaKey.setPublicKey(RSAKeyManage.loadPublicKey(pubKeyFname));
					
					System.out.print("개인키를 저장한 파일 이름: ");
					String privateKeyFname = sc.next();
					rsaKey.setPrivateKey(RSAKeyManage.loadPrivateKey(privateKeyFname));
					
					System.out.println("[실행결과] 대칭키가 모두 로드되었습니다.");
					success = true;
				}  catch(FileNotFoundException e) {
					System.out.println("입력이 잘못되었습니다. 처음부터 다시 입력하세요\n");
				}
			}
		}
		else {
			//입력이 잘못들어왔을때
		}
		}
		//전자서명을 생성함
		SignManage signInfo = new SignManage("RSA", "SHA256withRSA");
		SignManage.createSign(signInfo, rsaKey.getPrivateKey(), plainTxt);
		System.out.println("\n[실행결과] 전자서명이 생성되었습니다.");
		
		//암호문 패키징함
		PlainPackage plainPack = new PlainPackage(plainTxt, signInfo.getSignature(), rsaKey.getPublicKey());
//		clearArray(plainTxt);
		
		//PlainPackage를 직렬화함 -- 암호화하기 위해서
		byte[] result = null;
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()){ 
			try(ObjectOutputStream oos = new ObjectOutputStream(baos)) {
				oos.writeObject(plainPack);
				result = baos.toByteArray();
			} catch(IOException e) {
				System.out.println("문제가 발생했습니다. 잠시후 다시 시도해주세요.");
				System.exit(1);
			}
		} catch(IOException e) {
			System.out.println("문제가 발생했습니다. 잠시후 다시 시도해주세요.");
			System.exit(1);
		}
		
		//대칭키로 암호화함
		System.out.println("\n[요청사항] 이력서 암호화를 위한 비대칭키 생성 또는 로드 메뉴를 선택하세요.");
		System.out.print("1. 새로운 대칭 키 생성 / 2. 파일에서 로드: ");
		
		AESKeyManage aesKeyInfo = new AESKeyManage("AES", 16);
		{
		int menu = sc.nextInt();
		
		if(menu == 1) {
			AESKeyManage.createAESKey(aesKeyInfo);
			System.out.print("대칭키를 저장할 파일 이름: ");
			String keyFname = sc.next();
			AESKeyManage.saveKey(aesKeyInfo, keyFname);
			
		} else if (menu == 2) {
			boolean success = false;
			while(!success) {
				try {
					System.out.print("비밀키를 저장한 파일 이름: ");
					String fname = sc.next();
					aesKeyInfo.setKey(AESKeyManage.loadKey(fname));
					System.out.println("[실행결과] 대칭 키가 로드되었습니다.");
					success = true;
				} catch(FileNotFoundException e) {
					System.out.println("입력이 잘못되었습니다. 처음부터 다시 입력하세요\n");
				}
			}
		} else {
			//입력이 잘못들어왔을떄
		}
		}
		
		//대칭키로 암호화
		byte[] encryptedContent = EncryptionEngine.encryptSaveUseAES(aesKeyInfo, result);
//		clearArray(result);
		System.out.println("[실행결과] 암호문이 생성되었습니다.");
		
		//기업의 인증서 받아옴
		PublicKey corpPK = null;
		boolean success = false;
		while(!success) {
			try {
				System.out.print("\n기업의 공개키를 저장한 파일 이름: ");
				String corpPKFname = sc.next();
				corpPK = RSAKeyManage.loadPublicKey(corpPKFname);
				System.out.println("[실행결과] 기업의 공개 키가 로드되었습니다.");
				success = true;
			} catch(FileNotFoundException e) {
				System.out.println("입력이 잘못되었습니다. 처음부터 다시 입력하세요\n");
			}
		}
				
		//시크릿 키를 암호화함
		byte[] encryptedSecretKey = EncryptionEngine.encryptUsePubKey(aesKeyInfo.getKey().getEncoded(), corpPK);

		//두 byte[]를 패키징해서 직렬화로 저장함.
		FinalPackage finPackage = new FinalPackage(encryptedSecretKey, encryptedContent);
//		clearArray(encryptedContent);
//		clearArray(encryptedSecretKey);
		
		System.out.print("\n암호화된 파일을 저장할 이름: ");
		String submitFname = sc.next();
		FinalPackage.writeObject(submitFname, finPackage);
		System.out.println(">>모든 암호화 과정과 전송이 성공적으로 완료되었습니다<<");
		
		clearArray(plainTxt);
		clearArray(result);
		clearArray(encryptedContent);
		clearArray(encryptedSecretKey);
		sc.close();
	}
	
	

	public static boolean decryptEngine() throws Exception {
		//파일 시스템에서 FinalPackage 가져오기
		Scanner sc = new Scanner(System.in);
		
		FinalPackage resumePack = null;
		{
		boolean success = false;
		while(!success) {
			try {
				System.out.print("\n저장된 암호화된 이력서 파일 이름: ");
				String packageFname = sc.next();
				resumePack = FinalPackage.readObject(packageFname);
				System.out.println("[실행결과] 암호화된 이력서 파일을 성공적으로 가지고 왔습니다.");
				success = true;
			} catch(Exception e) {
				System.out.println("입력이 잘못되었습니다. 처음부터 다시 입력하세요\n");
			}
		}
		}

		//기업의 사설키 가져오기
		System.out.print("\n저장된 기업의 사설키 파일 이름: ");
		String priKeyFname = sc.next();
		
		RSAKeyManage rsaKey = new RSAKeyManage();
		rsaKey.setPrivateKey(RSAKeyManage.loadPrivateKey(priKeyFname));
		System.out.println("[실행결과] 사설키 파일을 성공적으로 가지고 왔습니다.");
		
		//전자봉투 해독하기
		AESKeyManage aesKey = new AESKeyManage("AES", 16);
		
		byte[] secretKeyBytes = EncryptionEngine.decryptUsePriKey(resumePack.getDigitalEnvelope(), rsaKey.getPrivateKey());
		System.out.println("\n[실행결과] 전자봉투가 해독되었습니다.");
		
		//secretKey 역직렬화하기
		Key secretKey = new SecretKeySpec(secretKeyBytes, "AES");
		aesKey.setKey(secretKey);
		clearArray(secretKeyBytes);
		System.out.println("[실행결과] 전자봉투속의 key를 가져왔습니다.");
		
		//비밀키로 암호문 해독하기
		byte[] decryptedDocument = EncryptionEngine.decryptUseAES(aesKey, resumePack.getEncryptedDocument());
		System.out.println("[실행결과] 암호문 해독이 완료되었습니다.");
		
		//PlainPackage 로 역직렬화하기
		PlainPackage plainPackage = null;
		try (ByteArrayInputStream bais = new ByteArrayInputStream(decryptedDocument)) {
	        try (ObjectInputStream ois = new ObjectInputStream(bais)) {
	            Object objectDocument = ois.readObject();
	            plainPackage = (PlainPackage) objectDocument;
	        } catch(IOException e) {
				System.out.println("문제가 발생했습니다. 잠시후 다시 시도해주세요.");
				System.exit(1);
			}
		} catch(IOException e) {
			System.out.println("문제가 발생했습니다. 잠시후 다시 시도해주세요.");
			System.exit(1);
		}
		clearArray(decryptedDocument);
		
		//공개키 획득하기
		PublicKey usersPubKey = plainPackage.getPublicKey();
		
		//해시값 서로 비교하기
		boolean isSameHash = SignManage.verificSign("SHA256withRSA", usersPubKey, plainPackage.getSignature(), plainPackage.getPlainTxt());
		sc.close();
		
		//일치함!! -> 플레인 텍스트 출력하기
		if(isSameHash) {
			System.out.println("\n----이력서----");
			System.out.println(new String(plainPackage.getPlainTxt()));
			return true;
		}
		else {
			System.out.println("\n----이력서----");
			System.out.println(new String(plainPackage.getPlainTxt()));
			return false;
		}
	}
	
	public static byte[] encryptUsePubKey(byte[] bytesTxt, PublicKey pubKey) throws Exception {
		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		cipher.init(Cipher.ENCRYPT_MODE, pubKey);
		return cipher.doFinal(bytesTxt);
	}
	
	public static byte[] encryptUsePriKey(byte[] sign, PrivateKey priKey) throws Exception {
		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		cipher.init(Cipher.ENCRYPT_MODE, priKey);
			return cipher.doFinal(sign);
	}
	
	public static byte[] decryptUsePubKey(byte[] encryptedMessage, PublicKey pubKey) throws Exception {
		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		cipher.init(Cipher.DECRYPT_MODE, pubKey);
		return cipher.doFinal(encryptedMessage);
	}
	
	public static byte[] decryptUsePriKey(byte[] encryptedMessage, PrivateKey priKey) throws Exception {
		Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
		cipher.init(Cipher.DECRYPT_MODE, priKey);
		return cipher.doFinal(encryptedMessage);
	}

	public static byte[] encryptSaveUseAES(AESKeyManage aesKeyInfo, byte[] content) throws Exception {
		Cipher cipher = Cipher.getInstance(aesKeyInfo.getAlgorithm());
		cipher.init(Cipher.ENCRYPT_MODE, aesKeyInfo.getKey());
		return cipher.doFinal(content);
	}
	
	public static byte[] decryptUseAES(AESKeyManage aesKeyInfo, byte[] encryptedContent) throws Exception{
		Cipher cipher = Cipher.getInstance(aesKeyInfo.getAlgorithm());
		cipher.init(Cipher.DECRYPT_MODE, aesKeyInfo.getKey());
		return cipher.doFinal(encryptedContent);
	}
	
	private static void clearArray(byte[] a) {
		for (int i = 0; i < a.length; i++) {
			a[i] = 0;
		}
		
	}
}
