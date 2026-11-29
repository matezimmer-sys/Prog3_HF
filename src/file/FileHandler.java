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
// =====================================================================================
//  FileHandler - a játékosok "adatbázisa" (név -> PlayerData), EGY fájlban.
//  Ezt neked kell megírnod; alább a teendők és kódjavaslatok (csak kommentben).
//
//  A BlackJackFrame ezt a 3 dolgot használja belőle:
//      new FileHandler(String path)                     -> betölti a fájlt
//      PlayerData getOrCreate(String name, int start)   -> meglévő vagy új játékos
//      void save()                                      -> az egész mapet kiírja
// =====================================================================================

// --- Importok, amik kelleni fognak ---------------------------------------------------
//  java.io.*                     (File, ObjectInputStream, ObjectOutputStream, FileInputStream, FileOutputStream, IOException)
//  java.util.HashMap
//  java.util.zip.GZIPInputStream / GZIPOutputStream   (opcionális tömörítés)
//  java.nio.file.Files, java.nio.file.StandardCopyOption   (a .tmp -> végleges átnevezéshez)
//
//  A régi importokból a GameController / Player / Scanner / BufferedReader már nem kell:
//  a FileHandler csak PlayerData-t ismer, a logic csomagot nem.

// --- Az osztály legyen PUBLIC, különben a BlackJackFrame nem látja ------------------
//  public class FileHandler {

// --- Mezők -----------------------------------------------------------------------------
//  private final File file;
//  private HashMap<String, PlayerData> players;   // kulcs: key(name)

// --- Konstruktor: betöltés ----------------------------------------------------------------
//  public FileHandler(String path)
//      file = new File(path);
//      players = new HashMap<>();
//      ha (!file.exists()) -> return;            // első indítás: üres "adatbázis", NEM hiba
//
//      try-with-resources (így a stream mindenképp bezárul):
//          ObjectInputStream in = new ObjectInputStream(new GZIPInputStream(new FileInputStream(file)))
//          players = (HashMap<String, PlayerData>) in.readObject();
//      catch (IOException | ClassNotFoundException e)
//          kiírod a hibát, és maradsz az üres mappel (sérült fájl esetén is induljon a játék)
//
//  FONTOS: itt CSAK olvasó streamet nyiss! Ha FileOutputStream-et is nyitnál ugyanarra
//  a fájlra, az azonnal kiüríti -> nem lenne mit beolvasni.
//  A (HashMap<...>) cast "unchecked" warningot ad, ez itt rendben van
//  (@SuppressWarnings("unchecked") a metódusra, ha zavar).

// --- Név normalizálás ------------------------------------------------------------------
//  private static String key(String name)
//      return name.trim().toLowerCase();     // "Mate" és " mate " ugyanaz a játékos
//
//  A PlayerData-ban viszont az eredeti (trim-elt) nevet tárold, azt látja a játékos.

// --- Lekérés / létrehozás -----------------------------------------------------------------
//  public PlayerData getOrCreate(String name, int startChips)
//      PlayerData d = players.get(key(name));
//      ha (d == null):
//          d = new PlayerData(name.trim(), startChips);
//          players.put(key(name), d);
//          save();                          // az új játékos azonnal bekerül a fájlba
//      return d;
//
//  Mivel a frame ugyanazt a PlayerData objektumot kapja meg, amit a map tárol,
//  a frame setter-hívásai (setBalance, setEndlessWins...) rögtön a mapben is látszanak,
//  a save()-nek így nem kell paraméter.

// --- Mentés ------------------------------------------------------------------------------
//  public void save()
//      File tmp = new File(file.getPath() + ".tmp");
//      try-with-resources:
//          ObjectOutputStream out = new ObjectOutputStream(new GZIPOutputStream(new FileOutputStream(tmp)))
//          out.writeObject(players);         // az EGÉSZ map egyben
//      // a try blokk VÉGE után (stream már lezárva -> a GZIP vége is kiíródott):
//      Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
//      catch (IOException e) -> hibaüzenet kiírása
//
//  Miért .tmp? Ha az írás félbeszakad (összeomlás), a régi fájl ép marad.
//  Miért close? GZIP-nél a fájl végét (trailer) csak a close() írja ki;
//  nélküle a fájl olvashatatlan. A try-with-resources ezt elintézi.

// --- Ha szerializáció helyett olvasható szöveges fájlt szeretnél ------------------------
//  Írás:   soronként  név \t balance \t wins \t streak   (BufferedWriter / PrintWriter)
//          FIGYELEM: bw.write(int) egy KARAKTERT ír, nem a számot!
//                    -> bw.write(String.valueOf(balance)) vagy PrintWriter.print(balance)
//  Olvasás: BufferedReader.readLine() ciklusban, line.split("\t"),
//           Integer.parseInt(...) a számokra, majd players.put(key(name), data)
//  Ilyenkor a PlayerData-nak nem kell Serializable-nek lennie.

//  }  // class vége
