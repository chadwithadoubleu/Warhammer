import java.awt.EventQueue;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JComboBox;
import javax.swing.AbstractListModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JTextField;
import javax.swing.ListModel;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JList;
import javax.swing.border.LineBorder;
import java.awt.Color;
import javax.swing.JButton;
import javax.swing.JTextArea;

public class FactionPicker extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField textField;
	private ArrayList<Unit> units;
	private JList list;
	private FactionPicker window;
	private String armyComp;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) 
	{//A Test to see if Jeff is real.
		EventQueue.invokeLater(new Runnable() 
		{
			public void run() 
			{
				try 
				{
					FactionPicker frame = new FactionPicker();
					frame.setVisible(true);
				} 
				catch (Exception e) 
				{
					e.printStackTrace();
				}
			}
		});
	}

	public FactionPicker() 
	{
		window = this;
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 950, 650);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		armyComp = "";

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JComboBox comboBox = new JComboBox();
		comboBox.setModel(new DefaultComboBoxModel(new String[] {"Imperium", "adepta sororitas", "adeptus custodes", "adeptus mechanicus", "adeptus titanicus", "astra militarum", "grey knights", "imperial agents", "imperial knights", "space marines", "Chaos", "chaos daemons", "chaos knights", "chaos space marines", "death guard", "thousand sons", "world eaters", "Xenos", "aeldari", "drukhari", "genestealer cults", "leagues of votann", "necrons", "orks", "t-au empire", "tyranids"}));
		comboBox.setBounds(10, 10, 400, 50);
		contentPane.add(comboBox);
		
		textField = new JTextField();
		textField.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			{
				String unitName = textField.getText();
				String factionName = (String)comboBox.getSelectedItem();
				Unit unit = WebDataFetcher.getUnit(unitName, factionName);
				units.add(unit);
				System.out.println(unit.rangedAttacks.size());
				String[] names = new String[units.size()];
				for (int i = 0; i < units.size(); i++)
				{
					names[i] = units.get(i).name;
				}
				list.setModel(new AbstractListModel() {
					Object[] values = names;
					public int getSize() {
						return values.length;
					}
					public Object getElementAt(int index) {
						return values[index];
					}
				});
			}
		});
		
		units = new ArrayList<Unit>();
		
		
		textField.setBounds(10, 100, 256, 40);
		contentPane.add(textField);
		textField.setColumns(10);
		
		String[] unitListData = {"Units:"};
		list = new JList(unitListData);
		list.setBorder(new LineBorder(new Color(0, 0, 0)));
		list.setBounds(20, 150, 250, 400);
		contentPane.add(list);
		
		JButton btnNewButton = new JButton("View Army");
		btnNewButton.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			{
				SimpleUnitViewerWindow unitViewer = new SimpleUnitViewerWindow(units, window, armyComp);
				unitViewer.setVisible(true);
			}
		});
		btnNewButton.setBounds(720, 10, 200, 40);
		contentPane.add(btnNewButton);
		
		JTextArea textAreaArmyComp = new JTextArea();
		textAreaArmyComp.setBounds(280, 100, 226, 204);
		contentPane.add(textAreaArmyComp);
		
		JButton btnNewButton_1 = new JButton("Add Units");
		btnNewButton_1.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			{
				String text = textAreaArmyComp.getText();
				
				String[] lines = text.split("\n");
				String faction = lines[1];
				faction = faction.substring(0,faction.length()-1);
				faction = faction.toLowerCase();
				System.out.println(faction);
				int index = 3;
				while (index < lines.length)
				{
					String line = lines[index];
					if (line.contains("Points"))
					{
						String unitName = line.substring(0,line.indexOf("(")-1);
						System.out.println(unitName);
						Unit unit = WebDataFetcher.getUnit(unitName, faction);
						units.add(unit);
						ArrayList<String> attackNames = new ArrayList<String>();
						
						index++;
						line = lines[index];
						System.out.println(index);
						while (index < lines.length && (line.contains("◦") || line.contains("•")))
						{
							System.out.println(index);
							if (line.contains("•"))
							{
								if (index+1 == lines.length  || !lines[index+1].contains("◦"))
								{
									attackNames.add(line.substring(line.indexOf('x')+2));
									System.out.println(line.substring(line.indexOf('x')+2));
								}
							}
							else if (line.contains("◦"))
							{
								attackNames.add(line.substring(line.indexOf('x')+2));
								System.out.println(line.substring(line.indexOf('x')+2));
							}
							
							index++;
							if (index < lines.length)
								line = lines[index];
						}
						
						ArrayList<Attack> attacks = unit.rangedAttacks;
						ArrayList<Attack> newAttacks = new ArrayList<Attack>();
						for (int i = 0; i < attacks.size(); i++)
						{
							boolean found = false;
							for (int q = 0; q < attackNames.size(); q++)
							{
								String tempName2 = attackNames.get(q);
								String tempName1 = attacks.get(i).name;
								tempName1 = tempName1.replace(" ", "");
								tempName2 = tempName2.replace(" ", "");
								
								if (tempName1.contains(tempName2))
								{
									found = true;
								}
							}
							if (found)
							{
								System.out.println("YES");
								newAttacks.add(attacks.get(i));
							}
							else
							{
								System.out.println("NO");
							}
						}
						unit.rangedAttacks = newAttacks;
						unit.meleeAttacks = newAttacks;
						
					}
					else
					{
						index++;
					}
					String[] names = new String[units.size()];
					for (int i = 0; i < units.size(); i++)
					{
						names[i] = units.get(i).name;
					}
					list.setModel(new AbstractListModel() {
						Object[] values = names;
						public int getSize() {
							return values.length;
						}
						public Object getElementAt(int index) {
							return values[index];
						}
					});
					
					
					
				}

				armyComp = text;
			}
		});
		btnNewButton_1.setBounds(290, 315, 216, 29);
		contentPane.add(btnNewButton_1);
		
		ArrayList<Faction> factions = new ArrayList<Faction>();
		
		loadArmies(factions);
	}
	
	public void loadArmies(ArrayList<Faction> armyNames)
	{

	}
}
