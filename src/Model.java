import java.util.ArrayList;

public class Model 
{
	public int movement,toughness,save,wounds,leadership,objectiveControl,invSave;
	public ArrayList<Attack> attackList;
	public String name;
	
	public Model(String _name, int _movement, int _toughness, int _save, int _wounds, int _leadership, int _objectiveControl, ArrayList<Attack> _attacks, int _invSave)
	{
		name = _name;
		movement = _movement;
		toughness = _toughness;
		save = _save;
		wounds = _wounds;
		leadership = _leadership;
		objectiveControl = _objectiveControl;
		attackList = _attacks;
		invSave = _invSave;
	}
	public Model(String _name, int _movement, int _toughness, int _save, int _wounds, int _leadership, int _objectiveControl, ArrayList<Attack> _attacks)
	{
		this(_name,_movement,_toughness,_save,_wounds,_leadership,_objectiveControl,_attacks,9);
		//System.out.println("AAAAAAAAAAAAAAAAAAAA");
		
	}
	public void attackUnit(Attack attack, Unit enemyUnit)
	{
		Model enemy = enemyUnit.models.get(0);
		int passes = attack.attacks;
		passes = hitRolls(attack.attacks,attack.bs);
		passes = woundRolls(passes,attack.strength,enemy.toughness);		
		passes = enemy.resolveSaves(passes,attack.ap);
		enemyUnit.recieveDamage(passes,attack.damage);
	}
	
	public int hitRolls(int attacks, int bs)
	{
		System.out.println("\nHit Rolls: ");
		System.out.println("Attacks: " + attacks + " \tBS/WS: " + bs);
		System.out.println();
		
		int passes = 0;
		for (int i = 0 ; i < attacks; i++)
		{
			int roll = roll();
			System.out.print(roll + "/" + bs + "  ");
			if (roll >= bs)
			{
				passes++;
				System.out.println("pass");
			}
			else
			{
				System.out.println();
			}
		}
		return passes;
	}
	public int woundRolls(int attacks, int strength, int toughness)
	{	
		int bs;
		if (strength >= toughness*2)
			bs = 2;
		else if (strength > toughness)
			bs = 3;
		else if (strength == toughness)
			bs = 4;
		else if (strength *2 <= toughness)
			bs = 6;
		else
			bs = 5;
		
		System.out.println("\nWound Rolls: ");
		System.out.println("Attacks: " + attacks + " \tRequired Roll: " + bs);
		System.out.println();
		int passes = 0;
		for (int i = 0 ; i < attacks; i++)
		{
			int roll = roll();
			System.out.print(roll + "/" + bs + "  ");
			if (roll >= bs)
			{
				passes++;
				System.out.println("pass");
			}
			else
			{
				System.out.println();
			}
		}
		return passes;
	}
	public int resolveSaves(int attacks,int ap)
	{
		System.out.println("\n\n\n\n\n\n\n" + invSave + "\n\n\n\n\\n\n\n\n");
		System.out.println("\nSave Rolls: ");
		System.out.println("Attacks: " + attacks + " \tRequired Roll: " + (save + ap));
		System.out.println();
		
		int saves = 0;
		for (int i = 0; i < attacks; i++)
		{
			int roll = roll();
			int bs = save + ap;
			if (bs > invSave)
			{	bs = invSave; System.out.println("Stuff");}
			System.out.print(roll + "/" + bs + "  ");
			if (roll >= bs)
			{
				System.out.println("save");
				saves++;
			}
			else
			{
				System.out.println();
			}
		}
		return attacks-saves;
	}
	public void recieveDamage(String damage)
	{
		int[] dmg = convertNameToNumbers(damage);
		int temp = 0;
		for (int q = 0; q < dmg[0]; q++)
		{
			temp += roll();
		}
		wounds -= temp + dmg[1];
	}
	public int roll()
	{
		return (int)(Math.random()*6+1);
	}
	public String toString()
	{
		return name;
	}
	public static int[] convertNameToNumbers(String name)//first number is D6 amount second is the + modifier I.E. D6+2 = {1,2}
	{
		int index = name.indexOf('D');
		
		int[] nums = new int[2];
		switch (index)
		{
			case -1:
				nums[0] = 0; nums[1] = Integer.parseInt(name);
				return nums;
			case 0:
				if (name.length() == 3)
				{
					nums[0] = 1;
					nums[1] = 0;
					return nums;
				}
				nums[0] = 1; nums[1] = Integer.parseInt(name.substring(3));
				return nums;
			default:
				nums[0] = Integer.parseInt(name.substring(0, name.indexOf(index))); nums[1] = Integer.parseInt(name.substring(index+3,name.length()));
				return nums;
		}
	}
	public Model clone()
	{
		return new Model(name,movement,toughness,save,wounds,leadership,objectiveControl,attackList,invSave);
	}
}

