import java.util.ArrayList;

public class UnitPrior
{
	public ArrayList<Model> models;
	public ArrayList<int[]> coordinates;
	public Model leader;
	
	public UnitPrior (ArrayList<Model> _models, ArrayList<int[]> tempCoordinates)
	{
		models = new ArrayList<Model>();
		for (int i = 0; i < _models.size(); i++)
		{
			models.add(_models.get(i).clone());
		}
		coordinates = tempCoordinates;
	}
	public void attackUnit(UnitPrior enemyUnit)
	{
		for (int i = 0; i < models.size(); i++)
		{
			Model model = models.get(i);
			for (int q = 0; q < model.attackList.size(); q++)
			{
				model.attackUnit(model.attackList.get(q), enemyUnit);
			}
		}
	}
	public void recieveDamage(int attacks, String damage)
	{
		for (int i = 0; i < attacks && models.size() > 0; i++)
		{
			models.get(0).recieveDamage(damage);
			if (models.get(0).wounds <= 0)
			{
				models.remove(0);
			}
		}
	}
	
	public UnitPrior clone()
	{
		ArrayList<Model> modelList = new ArrayList<Model>();
		for (int i = 0; i < models.size(); i++)
		{
			modelList.add(models.get(i).clone());
		}
		
		return new UnitPrior(modelList,coordinates);
	}
}
