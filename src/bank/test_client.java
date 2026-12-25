package bank;

public class test_client {
	public static void main()
	{try
	{Client c1=new Client("123","islem","bensalah","20880271","nahj outik","bensalahislem@gmail.com");
     System.out.println(c1);
	}
	catch (exceptionid | exceptionphone |exceptionmail | formatexception e) {
	    System.out.println(e.getMessage());
	}
	}
}
