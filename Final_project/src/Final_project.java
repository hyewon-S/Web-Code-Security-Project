
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Final_project {

	public static void main(String[] args) throws Exception {
		// TODO Auto-generated method stub
		Scanner sc = new Scanner(System.in);
		
		System.out.print("== 이력서 보호 및 제출 시스템 == \n"
				+ "1. 이력서 작성 및 제출\n2. 기업 측 이력서 열람 및 검증 \n입력: ");
		int menu = sc.nextInt();
		
		if(menu == 1) {
			System.out.println("\n==이력서 작성==");
			System.out.print("이름: ");
			String name = sc.next();
			
			System.out.print("이메일: ");
			String email = sc.next();
			
			System.out.print("휴대전화: ");
			String phone = sc.next();
			sc.nextLine();
			
			System.out.print("경력: ");
			String career = sc.nextLine();
			
			boolean success = false;
			Date birth = null;
			while(!success) {
				System.out.print("생년월일 (YYYY-MM-DD): ");
				try {
					birth = new SimpleDateFormat("yyyy-MM-dd").parse(sc.next());
					success = true;
				} catch (ParseException e) {
					System.out.println("입력 형식이 잘못되었습니다! 다시 입력하세요.");
				}
			}
			
			Resume resume = new Resume(name, email, phone, career, birth, new Date());
			System.out.println(resume);
			
			email = phone = career = "";
			
			try {
				EncryptionEngine.createEncryptedTxt(resume.toString().getBytes());
			} catch(Exception e) {
				System.out.println("\n알수 없는 오류가 발생했습니다. 프로그램을 다시 실행하세요.");
				System.exit(1);
			}
		}
		else if(menu == 2) {
			try {
				boolean result = EncryptionEngine.decryptEngine();
				if(result) {
					System.out.println("\n[실행결과] 이 파일은 검증된 파일입니다.");
				} else {
					System.out.println("\n[실행결과] 이 파일은 손상되었습니다.");
				}
			} catch(Exception e) {
				System.out.println("\n알수 없는 오류가 발생했습니다. 프로그램을 다시 실행하세요.");
				e.printStackTrace();
				System.exit(1);
			}
		}
		else {
			//입력이 잘못된 경우..
			System.out.println("입력이 잘못되었습니다! 다시 프로그램을 실행하세요.");
		}
		sc.close();
	}

}
