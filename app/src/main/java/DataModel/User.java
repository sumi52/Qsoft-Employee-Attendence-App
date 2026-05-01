package DataModel;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;


@Entity(tableName = "Users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int dbid;
    private String pin;

    private String indate;
    private String intime;
    private String ext_date;
    private String ext_time;
    private String status;
    String photo_path = null;


    private String sync_status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDbid() { return dbid; }
    public void setDbid(int dbid) { this.dbid = dbid; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }

    public String getIndate() { return indate; }
    public void setIndate(String indate) { this.indate = indate; }

    public String getIntime() { return intime; }
    public void setIntime(String intime) { this.intime = intime; }

    public String getExt_date() { return ext_date; }
    public void setExt_date(String ext_date) { this.ext_date = ext_date; }

    public String getExt_time() { return ext_time; }
    public void setExt_time(String ext_time) { this.ext_time = ext_time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPhoto_path() { return photo_path; }
    public void setPhoto_path(String photo_path) { this.photo_path = photo_path; }


    public String getSync_status() { return sync_status; }
    public void setSync_status(String sync_status) { this.sync_status = sync_status; }

}