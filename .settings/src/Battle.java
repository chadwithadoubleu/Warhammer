import java.util.ArrayList;

public class Battle 
{
	public static int startBattle(Unit p1Unit,Unit p2Unit)
	{
		int distance = 0;
		while (true)
		{
			if (distance > 0)
				distance -= 10;
			System.out.println("p1 Unit Turn: \n\n");
			for (Model model: p1Unit.models)
			{
				ArrayList<Attack> attackList = model.attackList;
				System.out.println(model.name + " attacks:\n");
				for (Attack attack: attackList)
				{
					System.out.println("resolving " + attack.name);
					if (attack.range >= distance)
						model.attackUnit(attack, p2Unit);
					else
						System.out.println("Distance too large (" + distance + ")\n");
					System.out.println("\nP2 Unit has " + p2Unit.models.size() + " models left.\n");
					for (int i = 0; i < p2Unit.models.size(); i++)
					{
						Model tempModel = p2Unit.models.get(i);
						System.out.println(tempModel.name + " has " + tempModel.wounds + " wounds left");
					}
					if (p2Unit.models.size() <= 0)
						return 1;
				}
			}
			System.out.println("p2 Unit Turn: \n\n");
			for (Model model: p2Unit.models)
			{
				ArrayList<Attack> attackList = model.attackList;
				System.out.println(model.name + " attacks:\n");
				for (Attack attack: attackList)
				{
					System.out.println("resolving " + attack.name);
					
					if (attack.range >= distance)
						model.attackUnit(attack, p1Unit);
					else
						System.out.println("Distance too large (" + distance + ")\n");
					System.out.println("\nP1 Unit has " + p1Unit.models.size() + " models left.\n");	
					for (int i = 0; i < p1Unit.models.size(); i++)
					{
						Model tempModel = p1Unit.models.get(i);
						System.out.println(tempModel.name + " has " + tempModel.wounds + " wounds left");
					}
					if (p1Unit.models.size() <= 0)
						return 2;
				}
			}
		}
	}
}
