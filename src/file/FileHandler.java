package file;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.zip.*;

public class FileHandler{
    private final File file;
    private HashMap<String,PlayerData> players;

    public FileHandler(String f){
        file = new File(f);
        players = new HashMap<>();
        if(!file.exists()) return;

        try{
            ObjectInputStream in = new ObjectInputStream(new GZIPInputStream(new FileInputStream(file)));
            players = (HashMap<String, PlayerData>) in.readObject();
            in.close();
        }catch(Exception e){
            players = new HashMap<String,PlayerData>();
            System.out.println(e.getMessage());
        }

    }

    private static String key(String name){
        return name.trim().toLowerCase();
    }

    public HashMap<String,PlayerData> getPlayers(){
        return players;
    }

    public PlayerData getOrCreate(String name, int startChips){
        PlayerData d = players.get(key(name));
        if(d==null){
            d = new PlayerData(name.trim(), startChips);
            players.put(key(name), d);
            save();
        }
        return d;
    }

    public void remove(String name){
        players.remove(key(name));
        save();
    }

    public void save(){
        File tmp = new File(file.getPath() + ".tmp");
        try{
            ObjectOutputStream out = new ObjectOutputStream(new GZIPOutputStream(new FileOutputStream(tmp)));
            out.writeObject(players);
            out.close();
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException e){
            System.out.println(e.getMessage());
        }
    }

    public void load(){
        try{
            ObjectInputStream in = new ObjectInputStream(new GZIPInputStream(new FileInputStream(file)));
            players = (HashMap<String, PlayerData>) in.readObject();
            in.close();
        }catch(Exception e){
            players = new HashMap<String,PlayerData>();
            System.out.println(e.getMessage());
        }
    }

}