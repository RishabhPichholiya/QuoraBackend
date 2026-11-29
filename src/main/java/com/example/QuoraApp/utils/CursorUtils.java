package com.example.QuoraApp.utils;

import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

public class CursorUtils {

    public static  boolean isValidCursor(String cursor){
        if(cursor ==null || cursor.isEmpty()){
            return false;
        }
        try{
            LocalDateTime.parse(cursor);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static LocalDateTime parseCursor(String cursor){
        if(!isValidCursor(cursor)){
            throw new IllegalArgumentException("Invalid cursor");
        }
        else{
            return LocalDateTime.parse(cursor);
        }
    }
}
