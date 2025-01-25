import java.util.ArrayList;

public class Attack
{
	public String range, attacks, bs, strength, ap;
	public String name, damage; 
	public String keywords;
	public Attack (String _name, String _range, String _attacks, String _bs, String _strength, String _ap, String _damage, String _keywords)
	{
		name = _name;
		range = _range;
		attacks = _attacks;
		bs = _bs;
		strength = _strength;
		ap = _ap;
		damage = _damage;
		keywords = _keywords;
	}
}
