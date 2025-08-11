//이력서 관리 클래스
import java.text.SimpleDateFormat;
import java.util.Date;

public class Resume {
	private String name;
	private String email;
	private String phone;
	private String career;
	private Date birth;
	private Date submitDate;
	
	Resume() {}
	Resume(String name, String email, String phone, String career, Date birth, Date submitDate) {
		this.name = name;
		this.email = email;
		this.phone = phone;
		this.career = career;
		this.birth = birth;
		this.submitDate = submitDate;
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getCareer() {
		return career;
	}
	public void setCareer(String career) {
		this.career = career;
	}
	public Date getBirth() {
		return birth;
	}
	public void setBirth(Date birth) {
		this.birth = birth;
	}
	public Date getSubmitDate() {
		return submitDate;
	}
	public void setSubmitDate(Date submitDate) {
		this.submitDate = submitDate;
	}
	
	@Override
	public String toString() {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
	
		return "\n이름: " + name + "\n이메일: " + email + "\n전화번호: " + phone + "\n학력 또는 경력: " + career + "\n생년월일: "
				+ formatter.format(birth) + "\n이력서 제출 날짜: " + formatter.format(submitDate) + "\n";
	}
	
	
}
