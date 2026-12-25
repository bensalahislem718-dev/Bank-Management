package bank;

public class Client {
    private String id;
    private String last_name, first_name;
    private String phone;
    private String email, address;
  
    public Client(String id, String last_name, String first_name, String phone, String address, String email)
            throws exceptionid, exceptionphone, exceptionmail, formatexception {
        setId(id);
        setLast_name(last_name);
        setFirst_name(first_name);
        setPhone(phone);
        setAddress(address);
        setEmail(email);
    }

    public String getId() { return id; }

    public void setId(String id) throws exceptionid, formatexception {
        if (id == null || !id.matches("\\d+"))
            throw new formatexception("The id must contain only digits!");
        if (id.matches("0+"))
            throw new exceptionid("The id can't be zero!");
        this.id = id;
    }

    public String getLast_name() { return last_name; }

    public void setLast_name(String last_name) throws formatexception {
        verif_name(last_name);
        this.last_name = last_name;
    }

    public String getFirst_name() { return first_name; }

    public void setFirst_name(String first_name) throws formatexception {
        verif_name(first_name);
        this.first_name = first_name;
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) throws exceptionphone, formatexception {
        if (phone == null || !phone.matches("\\d+"))
            throw new formatexception("The phone must contain only digits!");
        if (phone.length() != 8)
            throw new exceptionphone("The phone must have 8 digits!");
        this.phone = phone;
    }

    public String getEmail() { return email; }

    public void setEmail(String email) throws exceptionmail, formatexception {
        if (email == null || email.isEmpty())
            throw new exceptionmail("The email is empty!");
        if (!email.contains("@"))
            throw new formatexception("The email must contain @ !");
        this.email = email;
    }

    public String getAddress() { return address; }

    public void setAddress(String address) throws formatexception {
        if (address == null || address.trim().isEmpty())
            throw new formatexception("Address is empty!");
        this.address = address;
    }

    private void verif_name(String name) throws formatexception {
        if (name == null || !name.matches("\\p{L}+([ '-]\\p{L}+)*"))
            throw new formatexception("Invalid name format!");
    }

    @Override
    public String toString() {
        return id + " - " + first_name + " " + last_name + " , " + phone + " , " + email + " ," + address;
    }
}
