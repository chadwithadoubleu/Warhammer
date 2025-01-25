import java.net.*;
import java.util.ArrayList;
import java.io.*;

public class WebDataFetcher 
{
    public static Unit getUnit(String unitName, String factionName) 
    {
        try 
        {
            Unit tempUnit = new Unit();
        	
        	String name = unitName;
            String faction = factionName;//Make Sure faction is lower-case for some reason
            
            for (int i = 1; i < name.length(); i++)
            {
            	if (name.substring(i-1,i).equals(" "))
            	{
            		name = name.substring(0,i) + name.substring(i,i+1).toUpperCase() + name.substring(i+1);
            	}
            }
            
        	name = name.replaceAll(" ", "-");
        	faction = faction.replaceAll(" ", "-");
        	
        	//Sample Valid Websites
        	//https://wahapedia.ru/wh40k10ed/factions/aeldari/Guardian-Defenders
        	//https://wahapedia.ru/wh40k10ed/factions/adepta-sororitas/Seraphim-Squad"
        	//https://wahapedia.ru/wh40k10ed/factions/chaos-knights/War-Dog-Karnivore
            
        	URL url = new URL("https://wahapedia.ru/wh40k10ed/factions/" + faction + "/" + name);
        	
        	HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            
            System.out.println(faction);
            System.out.println(name);
            

            // Reading the response
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();

            while ((line = reader.readLine()) != null) 
            {
                response.append(line);
                response.append("\n");
            }
            reader.close();
            
            int index = response.indexOf("dsProfileWrapLeft");
            
            String[] values = getUnitValues(response.substring(index, index + 2000));
            
            
            tempUnit.name = name;
            tempUnit.m = values[0];
            tempUnit.t = values[1];
            tempUnit.sv = values[2];
            tempUnit.w = values[3];
            tempUnit.ld = values[4];
            tempUnit.oc = values[5];
            
            /*
            System.out.println("name: " + name);
            System.out.println("m:    " + values[0]);
            System.out.println("t:    " + values[1]);
            System.out.println("sv:   " + values[2]);
            System.out.println("w:    " + values[3]);
            System.out.println("ld:   " + values[4]);
            System.out.println("oc:   " + values[5]);
            */
            
            String invulSave = "";
            index = response.indexOf("dsCharInvulValue");
            if (index != -1)
            {
            	invulSave = response.substring(index, index + 100);
            	index = invulSave.indexOf("dsCharInvulValue");
            	invulSave = invulSave.substring(index + 28, index + 30);
            	//System.out.println("ivl: " + invulSave);
            	if (invulSave.contains(">"))
            	{
            		invulSave = invulSave.substring(1) + "+";
            	}
            }
            
            
            index = response.indexOf("wTable2_short pad2626");
            
            String smallerResponse = response.substring(index, index + 20000);
            
            //System.out.println(smallerResponse);
            
            
            ArrayList<Attack> attacks = new ArrayList<Attack>();
            while (smallerResponse.indexOf("<span>") != -1 && smallerResponse.indexOf("<span>") < smallerResponse.indexOf("</table>"))
            {
            	index = smallerResponse.indexOf("<span>");
            	int index2 = smallerResponse.indexOf("</span>");
            	int indexBracket = smallerResponse.indexOf("]");
            	String attackName = "";
            	if (indexBracket != -1)
            	{
            		attackName = smallerResponse.substring(index + 6, smallerResponse.indexOf("]")+1);
            	}
            	else
            	{
            		attackName = smallerResponse.substring(index + 6, index2);
            	}
            	
            	String keyWords = "";
            	if (attackName.contains("["))
            	{
            		keyWords = "[";
            		int index4 = attackName.indexOf("[");
            		int index5 = attackName.indexOf("]");
            		String keyWordsResponse = attackName.substring(index4+1,index5+1);
            		
            		while (keyWordsResponse.indexOf("</span></span>") > -1)
            		{
                		index4 = keyWordsResponse.indexOf("\"tt kwbu\">");
                		index5 = keyWordsResponse.indexOf("</span>");
                		
                		String keyWord = keyWordsResponse.substring(index4+10,index5);
                		//keyWordsResponse = keyWordsResponse.substring(index5+1);
                		keyWords += keyWord;

                		if (index5 != keyWordsResponse.indexOf("</span></span>"))
                		{
                    		keyWordsResponse = keyWordsResponse.substring(index5+1);
                    		index4 = keyWordsResponse.indexOf("\"tt kwbu\">");
                    		index5 = keyWordsResponse.indexOf("</span>");
                    		keyWord = keyWordsResponse.substring(index4+10,index5);
                    		
                    		keyWords += " " + keyWord;
                		}
                		keyWords += ", ";
                		keyWordsResponse = keyWordsResponse.substring(index5+10);                		
            		}
            		//String keyWord = keyWordsResponse.substring(index4+10,index5);
            		//keyWordsResponse = keyWordsResponse.substring(index5+1);
            		if (keyWords.length() > 2)
            		keyWords = keyWords.substring(0,keyWords.length()-2);
            		keyWords += "]";
            		
            		int index3 = attackName.indexOf("<span");
            		attackName = attackName.substring(0,index3);
            	}
            	
            	smallerResponse = smallerResponse.substring(index2+1);
            	
            	//System.out.println(smallerResponse);
            	
            	int indexPointy = smallerResponse.indexOf("tooltipPointy");
            	int indexDiv = smallerResponse.indexOf("</div>");
            	boolean subAttack = false;
            	if (indexPointy != -1 && indexPointy < indexDiv)
            	{
            		subAttack = true;
            		smallerResponse = smallerResponse.substring(indexDiv+1);
            	}
            	
            	String[] vals = new String[6];
            	for (int i = 0; i < 6; i++)
            	{
            		index = smallerResponse.indexOf("\"ct pad2626\">");
                	index2 = smallerResponse.indexOf("</div>");
                	vals[i] = smallerResponse.substring(index + 13, index2);
                	vals[i] = vals[i].replace("&#34;", "\"");
                	smallerResponse = smallerResponse.substring(index2+1);
            	}
            	
               Attack attack = new Attack(attackName,vals[0],vals[1],vals[2],vals[3],vals[4],vals[5],keyWords);
               attacks.add(attack);
  
               /*
               System.out.println(attack.name);
               System.out.println(attack.range);
               System.out.println(attack.attacks);
               System.out.println(attack.bs);
               System.out.println(attack.strength);
               System.out.println(attack.ap);
               System.out.println(attack.damage);
               System.out.println(attack.keywords);
               System.out.println();
               */
            }
            

            index = response.indexOf("ABILITIES");
            smallerResponse = response.substring(index, index + 10000);
            int index2 = smallerResponse.indexOf("FACTION:");
            
            String coreAbilitiesResponse = smallerResponse.substring(0,index2);
            String factionAbilitiesResponse = smallerResponse.substring(index2,index2 + 1000);
            String additionalAbilitiesResponse = smallerResponse.substring(index2,index2+5000);

            int index4 = factionAbilitiesResponse.indexOf("</div>");
            factionAbilitiesResponse = factionAbilitiesResponse.substring(0,index4);
            
            additionalAbilitiesResponse = additionalAbilitiesResponse.substring(index4);
            int index5 = additionalAbilitiesResponse.indexOf("WARGEAR ABILITIES");
            if (index5 != -1)
            {
            	additionalAbilitiesResponse = additionalAbilitiesResponse.substring(0,index5);
            }
            else
            {
            	additionalAbilitiesResponse = additionalAbilitiesResponse.substring(0,additionalAbilitiesResponse.indexOf("UNIT COMPOSITION"));
           	}
            
            String coreAbilities = "CORE: ";
            coreAbilities += getAbilities(coreAbilitiesResponse);
            System.out.println(coreAbilities);
            
            String factionAbilities = "FACTION: ";
            factionAbilities += getAbilities(factionAbilitiesResponse);
            System.out.println(factionAbilities);
            
            String additionalAbilities = cutOutLinks(additionalAbilitiesResponse);
            
            while (additionalAbilities.indexOf('.') != -1)
            {
            	index = additionalAbilities.indexOf('.');
            	additionalAbilities= additionalAbilities.substring(0,index) + "7" + additionalAbilities.substring(index+1);
            }
            while (additionalAbilities.indexOf("7 ") != -1)
            {
            	index = additionalAbilities.indexOf("7 ");
            	additionalAbilities= additionalAbilities.substring(0,index) + ". " + additionalAbilities.substring(index+1);
            }
            while (additionalAbilities.indexOf('7') != -1)
            {
            	index = additionalAbilities.indexOf('7');
            	additionalAbilities= additionalAbilities.substring(0,index) + ".\n" + additionalAbilities.substring(index+1);
            }
            
            //additionalAbilities = additionalAbilities.replaceAll("777 ",". ");
            //additionalAbilities = additionalAbilities.replaceAll("777",".\n");
            System.out.println(additionalAbilities);
            
            String[] abilities = new String[3];
            abilities[0] = coreAbilities;
            abilities[1] = factionAbilities;
            abilities[2] = additionalAbilities;
            
            tempUnit.abilities = abilities;
            tempUnit.rangedAttacks = attacks;
            tempUnit.meleeAttacks = attacks;
            tempUnit.invl = invulSave;
            
            return tempUnit;
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
            System.out.println("Error Occured of some sort");
        }
        return null;
    }
    
    public static String cutOutLinks(String _text)
    {
    	String text = _text;
    	while (text.indexOf('>') != -1 && text.indexOf('<') != -1)
    	{
    		int index1 = text.indexOf('>');
    		int index2 = text.indexOf('<');
    		
    		text = text.substring(0,index2) + text.substring(index1+1);
    	}
    	return text;
    }
    
    public static String getAbilities(String coreAbilitiesResponse)
    {
        String coreAbilities = "";
        
        while (coreAbilitiesResponse.indexOf("</span></span>") > -1)
		{
    		int index4 = coreAbilitiesResponse.indexOf("\"tt kwbu\">");
    		int index5 = coreAbilitiesResponse.indexOf("</span>");
    		
    		String keyWord = coreAbilitiesResponse.substring(index4+10,index5);
    		//keyWordsResponse = keyWordsResponse.substring(index5+1);
    		coreAbilities += keyWord;

    		while (index5 != coreAbilitiesResponse.indexOf("</span></span>"))
    		{
        		coreAbilitiesResponse = coreAbilitiesResponse.substring(index5+1);
        		index4 = coreAbilitiesResponse.indexOf("\"tt kwbu\">");
        		index5 = coreAbilitiesResponse.indexOf("</span>");
        		keyWord = coreAbilitiesResponse.substring(index4+10,index5);
        		
        		coreAbilities += " " + keyWord;
    		}
    		coreAbilities += ", ";
    		coreAbilitiesResponse = coreAbilitiesResponse.substring(index5+10);                		
		}
        if (coreAbilities.length() > 0)
        	coreAbilities = coreAbilities.substring(0,coreAbilities.length()-2);
        
        return coreAbilities;
    }
    
 
    //Removes the additional text, and returns the number value found.
    public static String trimUntilNextNum(String text)
    {
        String searchVal = "div class=\"dsCharValue dsColor";
        int index2 = text.indexOf(searchVal);
        int index3 = text.indexOf("</div></div></div>");
        
        String m = text.substring(index2 + searchVal.length() + 4,index3);
        if (m.contains(">"))
        {
        	m = m.substring(1);
        }
        m = m.replaceAll("&#34;", "\"");
        
        //System.out.println("\n\n\n\n\n" + "Value Found:  " + m);
        
        
        return m;
    }
    
    
    public static String[] getUnitValues(String text)
    {
    	//System.out.println(text);
        
        String[] values = new String[6];
        
        for (int i = 0; i < 6; i++)
        {
        	values[i] = trimUntilNextNum(text);
        	text = text.substring(text.indexOf("</div></div></div>") + 1);
        }
        //System.out.println(text);
        return values;
    }
    
    
}