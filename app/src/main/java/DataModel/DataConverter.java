package DataModel;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;

public class DataConverter {

    /*public static byte[] convertImage2Bytearray(Bitmap bitmap){
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 0, stream);
        return stream.toByteArray();

    }*/

    public static Bitmap convertByteArray2Image(byte[] array) {
        return BitmapFactory.decodeByteArray(array, 0, array.length);
    }


    /*public static Bitmap converByteArray2Image(byte[] image) {
        return BitmapFactory.decodeByteArray(image, 0, image.length);
    }*/

    public static byte[] convertImage2Bytearray(Bitmap bitmap){
        if (bitmap == null) return null; // Safety check
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        /**Tip: 0 quality is very low. Use 50-80 for a better balance.*/
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream);
        return stream.toByteArray();
    }

    /** Fixed: Added null check to prevent "Attempt to get length of null array"*/
    public static Bitmap converByteArray2Image(byte[] array) {
        if (array == null || array.length == 0) {
            return null;
        }
        return BitmapFactory.decodeByteArray(array, 0, array.length);
    }
}
