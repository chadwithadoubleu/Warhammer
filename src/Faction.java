import java.util.ArrayList;

public class Faction 
{
	public String name;
	public ArrayList<Detachment> detachments = new ArrayList<Detachment>();
	public ArrayList<Unit> units = new ArrayList<Unit>();
	public String ability;
	
	public Faction(String _name, ArrayList<Detachment> _detachments, ArrayList<Unit> _units, String _ability)
	{
		name = _name;
		detachments = _detachments;
		units = _units;
		ability = _ability;
	}
}
