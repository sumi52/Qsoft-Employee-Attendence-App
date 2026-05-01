package DataModel;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;


@Dao
public interface UserInfoDAO {

    @Query("SELECT * FROM user_info ORDER BY id ASC LIMIT 1")
    UserInfo getFirstPending();

    @Query("SELECT * FROM user_info ORDER BY indate DESC, intime DESC")
    List<UserInfo> getAllUserInfo();

    @Query("SELECT * FROM user_info WHERE pin = :pin ORDER BY indate DESC, intime DESC")
    List<UserInfo> getAllUserInfoByPin(String pin);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserInfo(UserInfo userInfo);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserInfos(List<UserInfo> userInfos);

    @Query("DELETE FROM user_info")
    void clearUserInfo();

    @Query("DELETE FROM user_info WHERE id = :id")
    void deleteById(int id);
    @Query("DELETE FROM user_info WHERE id = :id")
    void deleteUserInfoId(int id);

    @Update
    void updateUserInfo(UserInfo userInfo);

    @Delete
    void deleteUserInfo(UserInfo userInfo);
}