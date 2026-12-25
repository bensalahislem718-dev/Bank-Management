package bank;

public class account {
	private Client owner;
	private int accountId;
	private String accountnumber ;
	private double balance ;
	private String accountType;
	public account(int id,String nbr,double balance , String acctype , Client owner)
	{ this.setAccountId(id);
	this.setAccountnumber(nbr);
	this.setAccountType(acctype);
	this.setBalance(balance);
	this.setOwner(owner);
	}
	public String getAccountnumber() {
		return accountnumber;
	}
	public void setAccountnumber(String accountnumber) {
		this.accountnumber = accountnumber;
	}
	public int getAccountId() {
		return accountId;
	}
	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}
	public double getBalance() {
		return balance;
	}
	public void setBalance(double balance) {
		this.balance = balance;
	}
	public String getAccountType() {
		return accountType;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
	public Client getOwner() {
		return owner;
	}
	public void setOwner(Client owner) {
		this.owner = owner;
	}
	
	

}
