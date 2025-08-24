package com.example.pathwaypalapp;

public class ReadWriteUsersDetails {

    public String DOB,DEGREE,GENDER,EMAIL,PASSWORD,CONFIRMPASSWORD;

    public ReadWriteUsersDetails()
    {

    };


    public ReadWriteUsersDetails(String textEmail,String textDoB,String textPwd,String textConfirmPwd,String textDegree,String textGender)
    {
        this.DOB = textDoB;
        this.DEGREE = textDegree;
        this.GENDER = textGender;
        this.EMAIL = textEmail;
        this.PASSWORD = textPwd;
        this.CONFIRMPASSWORD = textConfirmPwd;
    }

}
