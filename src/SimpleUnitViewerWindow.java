import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.border.EmptyBorder;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.Font;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;

import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.AbstractListModel;
import javax.swing.ListSelectionModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextPane;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import javax.swing.JTextArea;

public class SimpleUnitViewerWindow extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JList list;
	public ArrayList modelList;
	public FactionPicker supWindow;
	private JComboBox comboBox;
	
	private ArrayList<Attack> attacksList;
	private String[] options;
	private JTextPane textPane;
	private JTable table;
	private JList listUnits;
	private String[][] data;
	private String[] columnNames;
	private JTable table_1;
	private String[][] attacksData;
	private String[] attacksColumnNames;
	private JTextPane textPane_1;

	/**
	 * Create the frame.
	 */
	
	/*
	public static void main(String[] args)
	{
		
		SimpleUnitViewerWindow window = new SimpleUnitViewerWindow(null, null);
		window.setVisible(true);
	}*/
	public SimpleUnitViewerWindow(ArrayList<Unit> units, FactionPicker _supWindow, String armyComp) 
	{
		supWindow = _supWindow;
		
		setTitle("View Army");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1920, 2820);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		
		contentPane.setLayout(null);
		
		list = new JList();
		list.setFont(new Font("Tahoma", Font.BOLD, 24));
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setModel(new AbstractListModel() {
			Object[] values = {""};
			public int getSize() {
				return values.length;
			}
			public Object getElementAt(int index) {
				return values[index];
			}
		});
		list.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                // Check if the event is not caused by the user clearing the selection
                if (!e.getValueIsAdjusting()) 
                {
                    // Get the selected value
                    String selectedItem = (String) list.getSelectedValue();
                    System.out.println("Selected item: " + selectedItem);
                    
                    String optionSelected = (String) comboBox.getSelectedItem();
                    String text = "None Selected";
                    switch (optionSelected)
                    {
                    	case "Strategems":
                    		if (selectedItem.equals("Persistent Assailants"))
                    		{
                    			text = "1CP\n\nWHEN: Fight phase.\r\n"
                    					+ "\r\n"
                    					+ "TARGET: One HERETIC ASTARTES unit from your army that was selected as the target of one or more attacks this phase and has not been selected to fight this phase.\r\n"
                    					+ "\r\n"
                    					+ "EFFECT: Until the end of the phase, each time a model in your unit makes an attack, you can re-roll the Hit roll, and if your unit is Below Half-strength you can re-roll the Wound roll as well.";
                    		}
                    		else if (selectedItem.equals("Brutal Attrition"))
                    		{
                    			text = "1CP\n\nWHEN: Fight phase, just after an enemy unit has selected its targets.\r\n"
                    					+ "\r\n"
                    					+ "TARGET: One HERETIC ASTARTES INFANTRY unit from your army (excluding DAMNED units) that was selected as the target of one or more of the attacking unit’s attacks.\r\n"
                    					+ "\r\n"
                    					+ "EFFECT: Until the end of the phase, each time a melee attack is allocated to your unit, after the attacking unit has finished making its attacks, roll one D6 (to maximum of six D6 per attacking unit): for each 4+, the attacking unit suffers 1 mortal wound.";
                    		}
                    		else if (selectedItem.equals("Pitiless Cannonade"))
                    		{
                    			text = "1CP\n\nWHEN: Your Shooting phase.\r\n"
                    					+ "\r\n"
                    					+ "TARGET: One HERETIC ASTARTES unit from your army that has not been selected to shoot this phase.\r\n"
                    					+ "\r\n"
                    					+ "EFFECT: Until the end of the phase, each time a model in your unit makes an attack that targets a unit that is Below Half-strength, a successful unmodified Hit roll of 5+ scores a Critical Hit";
                    		}
                    		else if (selectedItem.equals("Point-Blank Destruction"))
                    		{
                    			text = "1CP\n\nWHEN: Your Shooting phase\r\n"
                    					+ "\r\n"
                    					+ "TARGET: One HERETIC ASTARTES unit from your army that is within Engagement Range of one or more enemy units and has not been selected to shoot this phase.\r\n"
                    					+ "\r\n"
                    					+ "EFFECT: Until the end of the phase, your unit’s ranged weapons (excluding Blast weapons) have the [PISTOL] ability.";
                    		}
                    		else if (selectedItem.equals("Steadfast Determination"))
                    		{
                    			text = "1CP\n\nWHEN: Your opponent’s Shooting phase, just after an enemy unit has selected its targets.\r\n"
                    					+ "\r\n"
                    					+ "TARGET: One HERETIC ASTARTES unit from your army (excluding DAMNED units) that was selected as the target of one or more of the attacking unit’s attacks.\r\n"
                    					+ "\r\n"
                    					+ "EFFECT: Until the end of the phase, models in your unit have the Feel No Pain 5+ ability.\r\n";
                    		}
                    		else//Siegecraft
                    		{
                    			text = "1CP\n\nWHEN: Start of your opponents Charge phase.\r\n"
                    					+ "\r\n"
                    					+ "TARGET: One HERETIC ASTARTES unit from your army.\r\n"
                    					+ "\r\n"
                    					+ "EFFECT: Until the end of the phase, each time an enemy unit selects your unit as a target of a charge, subtract 2 from the Charge roll (this is not cumulative with any other negative modifiers to that Charge roll).";
                    		}
                    	break;
                    	case "Enhancements":
                    		if (selectedItem.equals("Bastion Plate"))
                    		{
                    			text = "10pts\n\nCHAOS LORD model only (excluding JUMP PACK models). Once per battle round, when a saving throw is failed for the bearer’s unit, you can change the Damage characteristic of that attack to 0.";
                    		}
                    		else if (selectedItem.equals("Iron Artifice"))
                    		{
                    			text = "10pts\n\nHERETIC ASTARTES INFANTRY model only. The bearers weapons have the [ANTI-VEHICLE 4+] and [ANTI-FORTIFICATION 4+] abilities.";
                    		}
                    		else if (selectedItem.equals("Ironbound Enmity"))
                    		{
                    			text = "15pts\n\nHERETIC ASTARTES model only. Each time the bearer makes an attack while within range of an objective marker, add 1 to the Wound roll.";
                    		}
                    		else
                    		{
                    			text = "20pts\n\nHERETIC ASTARTES model only. In your Shooting phase, after the bearer has shot, select one enemy unit hit by one or more of those attacks. Until the end of the phase, that enemy unit cannot have the Benefit of Cover.";
                    		}
                    	break;
                    	
                    	case "Army Rules":
                    		if (selectedItem.equals("Dark Pacts"))
                    		{
                    			text = "If your Army Faction is HERETIC ASTARTES, each time a unit with this ability is selected to shoot or fight, it can make a Dark Pact. If it does, it must first take a Leadership test before any effects of that Dark Pact are resolved; if that test is failed, that unit suffers D3 mortal wounds. Then, select one of the following abilities for that unit’s weapons to gain until the end of the phase:\n\n"
                    					+ "[Lethal Hits]\n"
                    					+ "[Sustained Hits 1]";
                    		}
                    		else//Iron Fortitude
                    		{
                    			text = "Each time a ranged attack targets a HERETIC ASTARTES unit from your army (excluding DAMNED units), if the Strength characteristic of that attack is greater than the Toughness characteristic of that unit, subtract 1 from the Wound roll.";
                    		}
                    		
                    	break;
                    }
                    textPane.setText(text);
                    
                }
            }
        });
		list.setBounds(960, 50, 400, 220);
		
		contentPane.add(list);
		
		String[] comboBoxOptions = {"Strategems","Army Rules", "Enhancements"};
		comboBox = new JComboBox(comboBoxOptions);
		options = new String[6];
		comboBox.addActionListener(new ActionListener() 
		{
			public void actionPerformed(ActionEvent e) 
			{
				if (comboBox.getSelectedItem() == "Strategems")
				{
					options[0] = "Persistent Assailants";
					options[1] = "Brutal Attrition";
					options[2] = "Pitiless Cannonade";
					options[3] = "Point-Blank Destruction";
					options[4] = "Steadfast Determination";
					options[5] = "SiegeCraft";
				}
				else if (comboBox.getSelectedItem() == "Army Rules")
				{
					options[0] = "Dark Pacts";
					options[1] = "Fellhammer Siege-host";
					options[2] = "";
					options[3] = "";
					options[4] = "";
					options[5] = "";
				}
				else
				{
					options[0] = "Bastion Plate";
					options[1] = "Iron Artifice";
					options[2] = "Ironbound Enmity";
					options[3] = "Warp Tracer";
					options[4] = "";
					options[5] = "";
				}
				list.setModel(new AbstractListModel() {
					Object[] values = options;
					public int getSize() {
						return values.length;
					}
					public Object getElementAt(int index) {
						return values[index];
					}
				});
				
			}
		});
		comboBox.setBounds(960, 10, 192, 22);
		contentPane.add(comboBox);
		
		textPane = new JTextPane();
		textPane.setBounds(960, 300, 400, 300);
		contentPane.add(textPane);
		
		
		String[] unitNames = new String[units.size()];
		for (int i = 0; i < unitNames.length; i++)
		{
			unitNames[i] = units.get(i).name;
		}
		listUnits = new JList(unitNames);
		listUnits.setFont(new Font("Tahoma", Font.BOLD, 24));
		listUnits.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listUnits.addListSelectionListener(new ListSelectionListener() 
		{
            public void valueChanged(ListSelectionEvent e) 
            {
                // Check if the event is not caused by the user clearing the selection
                if (!e.getValueIsAdjusting()) 
                {
                    // Get the selected value
                    String selectedItem = (String) listUnits.getSelectedValue();
                    System.out.println("Selected item: " + selectedItem);
                    
                    String text = "None Selected";
                    
                    Unit unit = null;
                    for (int i = 0; i < units.size(); i++)
                    {
                    	if (selectedItem.equals(units.get(i).name))
                    	{
                    		unit = units.get(i);
                    	}
                    }
                    
                    
	            	data[1][0] = unit.m;
	                data[1][1] = unit.t;
	                data[1][2] = unit.sv;
	                data[1][3] = unit.w;
	                data[1][4] = unit.ld;
	                data[1][5] = unit.oc;
	                if (unit.invl != "")
	                {
		                data[0][6] = "INVL";
		                data[1][6] = unit.invl;
	                }
	                else
	                {
		                data[0][6] = "";
		                data[1][6] = "";
	                }
	                
            		for (int i = 1; i < 20; i++)
                    {
                    	for (int q = 0; q < 8; q++)
                    	{
                    		attacksData[i][q] = "";
                    	}
                    }
            		ArrayList<Attack> attacks = unit.rangedAttacks;
            		for (int i = 0; i < attacks.size(); i++)
            		{
            			Attack attack = attacks.get(i);
            			attacksData[i+1][0] = attack.name;
            			attacksData[i+1][1] = attack.range;
            			attacksData[i+1][2] = attack.attacks;
            			attacksData[i+1][3] = attack.bs;
            			attacksData[i+1][4] = attack.strength;
            			attacksData[i+1][5] = attack.ap;
            			attacksData[i+1][6] = attack.damage;
            			attacksData[i+1][7] = attack.keywords;
            		}
            		
            		String abilities = "";
            		abilities = unit.abilities[0] + "\n" + unit.abilities[1] + "\n" + unit.abilities[2];
                    
                    DefaultTableModel model = new DefaultTableModel(data, columnNames);
                    table.setModel(model);

                    DefaultTableModel modelAttacks = new DefaultTableModel(attacksData, attacksColumnNames);
                    table_1.setModel(modelAttacks);
                    textPane_1.setText(abilities);

            		table_1.setRowHeight(0, 10);
                }
            };
		});
		listUnits.setBounds(10, 10, 400, 210);
		contentPane.add(listUnits);
		JScrollPane unitScroller = new JScrollPane(listUnits);
		unitScroller.setBounds(10,10,400,210);
		contentPane.add(unitScroller);
		
		
        data = new String[2][7];
        data[0][0] = "M";
        data[0][1] = "T";
        data[0][2] = "SV";
        data[0][3] = "W";
        data[0][4] = "LD";
        data[0][5] = "OC";
        
        // Column names for the table
        columnNames = new String[7];

        // Create the table model with the data and column names
        DefaultTableModel model = new DefaultTableModel(data, columnNames);

		table = new JTable(model);
		table.setRowHeight(50);
		table.setFillsViewportHeight(true);
		table.setFont(new Font("Tahoma", Font.PLAIN, 24));
		table.setBounds(10, 240, 500, 100);
		contentPane.add(table);
		
		attacksData = new String[20][8];
		
		attacksColumnNames = new String[8];
		attacksColumnNames[0] = "Attack";
		attacksColumnNames[1] = "Range";
		attacksColumnNames[2] = "A";
		attacksColumnNames[3] = "BS";
		attacksColumnNames[4] = "S";
		attacksColumnNames[5] = "AP";
		attacksColumnNames[6] = "D";
		attacksColumnNames[7] = "Abilities";
		DefaultTableModel modelAttacks = new DefaultTableModel(attacksData, attacksColumnNames);
		
		table_1 = new JTable(modelAttacks);
		table_1.setRowHeight(26);
		table_1.setRowHeight(0, 10);
		//table_1.setEditingColumn();
		table_1.setCellSelectionEnabled(true);
		table_1.setColumnSelectionAllowed(true);
		table_1.setBounds(10, 350, 920, 235);
		
		contentPane.add(table_1);
		
		JScrollPane scrollPane = new JScrollPane(table_1);
		scrollPane.setBounds(10,350,920,235);
		contentPane.add(scrollPane);

		
		textPane_1 = new JTextPane();
		textPane_1.setFont(new Font("Tahoma", Font.PLAIN, 14));
		textPane_1.setBounds(10, 650, 1350, 150);
		contentPane.add(textPane_1);
		
		String txt = armyComp;
		
		JTextArea textArea = new JTextArea(txt);
		textArea.setFont(new Font("Tahoma", Font.PLAIN, 14));
		textArea.setBounds(670, 11, 260, 330);
		contentPane.add(textArea);
		

		JScrollPane scroller = new JScrollPane(textArea);
		scroller.setBounds(420,11,320,209);
		contentPane.add(scroller);
		
		
	}
	public void setInvis(boolean trans)
	{
		setVisible(!trans);
	} 
}
