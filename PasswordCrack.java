import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;


public class PasswordCrack {
    

    public static class Passwordentry{
        String account; String salt; String encryptedPassword; Boolean found;
        Passwordentry(String account, String salt, String encryptedPassword){
            this.account=account;
            this.salt=salt;
            this.encryptedPassword=encryptedPassword;
            this.found=false;
        }

    }
    
    public static void main(String[] args) {

        
        if(args.length!=2){
            System.err.println("provide two arguments only, first argument should be dictionary file, second should be password file");
            System.exit(1);
        }
        String dictionaryInput= args[0];
        String passwordInput=args[1];
        

        List<String> dictWords = new ArrayList<>();
        try(BufferedReader buffer=new BufferedReader(new FileReader(dictionaryInput))){
        String dictWord;
            while ((dictWord=buffer.readLine() ) !=null){
                dictWord = dictWord.trim();
                if (!dictWord.isEmpty())  dictWords.add(dictWord);
            } 
        } catch (IOException e) {
                    System.err.println("could not read dictionary file");
                    System.exit(1);
                }

                List <Passwordentry> users=extractPasswordInfo(passwordInput);
                for(String word:dictWords){
                // first try hashing dictwords
                //System.out.println("testing "+word);
                tryHash(word, users);   } 
                

                //System.out.println("LEVELONE");
                for(String word:dictWords){

                for(String m1:mangleLine(word)){
                    tryHash(m1, users);
                    //System.out.println(m1);
                }
            }
                
               // System.out.println("LEVEL2");
                for(String word:dictWords){
                for(String m1:mangleLine(word)){
                    
                    for(String m2:mangleLine(m1)){
                        tryHash(m2, users);
                    }
                    
                }}
            
            

            
             } 

    public static List<Passwordentry> extractPasswordInfo(String passwordInput){
            List<Passwordentry> entries=new ArrayList<>();
            try(BufferedReader buffer= new BufferedReader(new FileReader(passwordInput))){
                String entryLine;
                while ((entryLine=buffer.readLine()) !=null) {
                    String[] entrycomponents = entryLine.split(":") ;

                    if (entrycomponents.length>2) {
                        String encryptedPassword= entrycomponents[1];
                        if (encryptedPassword.length()>=13) {
                            String salt= encryptedPassword.substring(0, 2);
                            entries.add(new Passwordentry(entrycomponents[0],salt, encryptedPassword));//System.out.println(salt+ encryptedPassword);
                        }   
                    }   
                }
                }catch(IOException e){
                    System.err.println("Password file is not in correct format, make sure it is in the following format: account:encrypted password data:uid:gid:GCOS-field:homedir:shell.");
                    System.exit(1);
            } return entries;
            
    }


    public static boolean tryHash(String guess, List <Passwordentry> accounts){
        guess = guess.trim();
        String firstEightOnly;
        
        if (guess.length()>8){
            firstEightOnly= guess.substring(0, 8);
        }else{
            firstEightOnly=guess;
        }

        for (Passwordentry entry:accounts){
            if(!entry.found){
               // System.out.println(firstEightOnly);
                String hashedGuess=jcrypt.crypt(entry.salt, firstEightOnly);
                //System.out.println(hashedGuess);
                if(hashedGuess.equals(entry.encryptedPassword)){
                    
                    System.out.println(firstEightOnly);
                    entry.found=true;
                    return true;

                }
            }
        }
        return false;
    }
     
    //-----MANGLES---
    public static Set<String> mangleLine(String dictWord){
        Set<String> mangledWords=new HashSet<>();

        for(char a='0';a<='9';a++){
            mangledWords.add(a+dictWord);
            mangledWords.add(dictWord+a);
            }
            
        for (char a = 'a'; a <= 'z'; a++) {
            mangledWords.add(a + dictWord); 
            mangledWords.add(dictWord + a); 
        }
    


            if(dictWord.length()>1){
                String deleteFirst=dictWord.substring(1);
                    mangledWords.add(deleteFirst);

                String deleteLast=dictWord.substring(0, dictWord.length()-1);
                    mangledWords.add(deleteLast);
                
            }

            String reverse =new StringBuilder(dictWord).reverse().toString();
                mangledWords.add(reverse);
            
            mangledWords.add(dictWord+dictWord);

            mangledWords.add(dictWord+reverse);
            
            mangledWords.add(reverse+dictWord);
            
            mangledWords.add(dictWord.toUpperCase(Locale.ROOT));

            mangledWords.add(dictWord.toLowerCase(Locale.ROOT));

            if (dictWord.length()>0) {
                String upperFirst= Character.toUpperCase(dictWord.charAt(0))+ dictWord.substring(1).toLowerCase();
                    mangledWords.add(upperFirst);
    
                String upperLast= Character.toLowerCase(dictWord.charAt(0))+ dictWord.substring(1).toUpperCase();
                    mangledWords.add(upperLast);
            }
            StringBuilder toggleCase=new StringBuilder();
            for(int i=0; i<dictWord.length();i++){
                char a=dictWord.charAt(i);
                if (i%2==0&& Character.isLetter(a)) {
                    toggleCase.append(Character.isLowerCase(a) ?
                    Character.toUpperCase(a): Character.toLowerCase(a));
                }else{
                    toggleCase.append(a);
                }
            }
                mangledWords.add(toggleCase.toString());
            

            return mangledWords;
        }
        
    }
