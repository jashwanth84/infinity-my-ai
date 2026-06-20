package com.example;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;

public class ContactHelper {
    private static final String TAG = "ContactHelper";
    private final Context context;

    public ContactHelper(Context context) {
        this.context = context;
    }

    /**
     * Resolves a contact name into a phone number.
     * Returns null if contact not found or no read contact permissions.
     */
    public String getContactNumberByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }

        ContentResolver cr = context.getContentResolver();
        Cursor cursor = null;
        try {
            cursor = cr.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME},
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?",
                new String[]{"%" + name + "%"},
                null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                if (numberIndex >= 0) {
                    String number = cursor.getString(numberIndex);
                    Log.d(TAG, "Resolved Name: " + name + " to Number: " + number);
                    return number;
                }
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Contacts permission lacking: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    /**
     * Attempts to place a CALL to the contact number with direct call or intent dial fallback.
     */
    public void dialPhoneNum(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) return;
        
        Intent intent;
        try {
            // DIRECT CALL requires CALL_PHONE run-time permission
            intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (SecurityException e) {
            Log.w(TAG, "CALL_PHONE permission lacking, falling back to DIAL pad instead: " + e.getMessage());
            intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }
}
