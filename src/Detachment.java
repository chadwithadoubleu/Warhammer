import java.util.ArrayList;

public class Detachment 
{
	public ArrayList<Strategem> strategems = new ArrayList<Strategem>();
	public ArrayList<Enhancement> enhancements = new ArrayList<Enhancement>();
	public String name, ability;
	
	public Detachment(String _name, ArrayList<Strategem> _strategems, ArrayList<Enhancement> _enhancements, String _ability)
	{
		name = _name;
		strategems = _strategems;
		enhancements = _enhancements;
		ability = _ability;
	}
}
