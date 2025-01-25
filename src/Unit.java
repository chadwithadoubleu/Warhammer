import java.util.ArrayList;

public class Unit 
{
	public String name;
	
	public ArrayList<Attack> rangedAttacks = new ArrayList<Attack>();
	public ArrayList<Attack> meleeAttacks = new ArrayList<Attack>();
	
	public String m,t,sv,w,ld,oc,invl;
	
	public String[] abilities = new String[3];
	public String _modelCount;
	public int pts = 0;
	
	public ArrayList<String> keywords = new ArrayList<String>();
	
	public Unit extraModelStats;
}
