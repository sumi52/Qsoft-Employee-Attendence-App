package DataModel;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
@Dao
public interface UserDAO {

    @Query("SELECT * FROM Users ORDER BY indate DESC, intime DESC")
    List<User> getAllUsers();

    @Query("SELECT * FROM Users WHERE pin = :pin ORDER BY indate DESC, intime DESC")
    List<User> getAllUsersByPin(String pin);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(User user);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUsers(List<User> users);

    @Query("DELETE FROM Users")
    void clearUsers();

    @Update
    void updateUser(User user);

    @Delete
    void deleteUser(User user);
}