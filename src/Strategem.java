import java.util.ArrayList;

public class Strategem 
{
	public String cost;
	public String phase;
	public String name;
	public String when;
	public String target;
	public String effect;
	public String restriction;
	public String source;
	
	public Strategem (String _name, String _cost, String _phase, String _when, String _target, String _effect, String _restriction, String _source)
	{
		name = _name;
		cost = _cost;
		phase = _phase;
		when = _when;
		target = _target;
		effect = _effect;
		restriction = _restriction;
		source = _source;
	}

}
