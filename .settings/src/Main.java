import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main 
{
	public static void main(String[] args)
	{
		System.out.println("Words");
		
		
		ArrayList<Model> presets = new ArrayList<Model>();
		loadModelPresets(presets);
		
		CreateUnitWindow window = new CreateUnitWindow(presets);
		window.setVisible(true);
		while (window.getUnit() == null)
		{
			try {
				Thread.sleep(20);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		Unit p1Unit = window.getUnit();
		
		CreateUnitWindow window2 = new CreateUnitWindow(presets);
		window2.setVisible(true);
		while (window2.getUnit() == null)
		{
			try {
				Thread.sleep(20);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		Unit p2Unit = window2.getUnit();
		
		int p1 = 0;
		int p2 = 0;
		for (int i = 1; i <= 1000; i++)
		{
			System.out.println("Game " + i);
			int temp;
			if (i%2 == 0)
			{
				temp = Battle.startBattle(p1Unit.clone(),p2Unit.clone());
				if (temp == 1)
					p1++;
				else
					p2++;
				System.out.println(temp + " player wins");
			}
			else
			{
				temp = Battle.startBattle(p2Unit.clone(),p1Unit.clone());
				if (temp == 2)
					p1++;
				else
					p2++;
				System.out.println(temp + " player lost");
			}
			
		}
		System.out.println("\n\n\n\n Final Stats: \n");
		System.out.println("p1 Wins: " + p1);
		System.out.println("p2 Wins: " + p2);
		System.out.println("p1 wins " + (p1/((double)p1+p2)*100) + "% of the time");
		System.out.println("p2 wins " + (p2/((double)p1+p2)*100) + "% of the time");
		
		
		
		SimpleUnitViewerWindow viewer = new SimpleUnitViewerWindow(preset[0]);
		viewer.setVisible(true);
	}
	
	public static void loadModelPresets(ArrayList<Model> presets)
	{
		System.out.println("Stuff 1");
		try
		{
			System.out.println("Stuff 2");
			Scanner infile = new Scanner(new File("Presets.txt"));
			while (infile.hasNextLine())
			{
				System.out.println("Stuff 3");
				String name = infile.nextLine();
				String temp = infile.nextLine();
				int movement = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);
				int toughness = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);
				int save = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);
				int wounds = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);
				int leadership = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);
				int objectiveControl = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);
				int invSave = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
				temp = temp.substring(temp.indexOf(',')+1);			
				int attackListLength = Integer.parseInt(temp);
				System.out.println("Length " + attackListLength);
				temp = temp.substring(temp.indexOf(',')+1);
				ArrayList<Attack> attackList = new ArrayList<Attack>();
				for (int i = 0; i < attackListLength; i++)
				{
					String aName = infile.nextLine();
					temp = infile.nextLine();
					int aRange = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
					temp = temp.substring(temp.indexOf(',')+1);
					int aAttacks = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
					temp = temp.substring(temp.indexOf(',')+1);
					int aBs = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
					temp = temp.substring(temp.indexOf(',')+1);
					int aStrength = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
					temp = temp.substring(temp.indexOf(',')+1);
					int aAp = Integer.parseInt(temp.substring(0, temp.indexOf(',')));
					String aDamage = infile.nextLine();
					String aKeywords = infile.nextLine();
					attackList.add(new Attack(aName, aRange, aAttacks, aBs, aStrength, aAp, aDamage,aKeywords));
				}
				presets.add(new Model(name,movement,toughness,save,wounds,leadership,objectiveControl,attackList,invSave));
			}
			infile.close();
		}
		catch (FileNotFoundException e)
		{
			System.out.println("Stuff 5");
			System.out.println("File \"Presets.txt\" not found.");
		}
		
	}
}
