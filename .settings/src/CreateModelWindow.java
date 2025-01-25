import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.border.EmptyBorder;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.AbstractListModel;
import javax.swing.ListSelectionModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.SpinnerNumberModel;

public class CreateModelWindow extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtName;
	private JSpinner txtMovement;
	private JSpinner txtSave;
	private JSpinner txtToughness;
	private JSpinner txtInvSave;
	private JSpinner txtObjectiveControl;
	private JSpinner txtLeadership;
	private JSpinner txtWounds;
	private JTextField lblKeyWords;
	private JList list;
	public ArrayList modelList;
	public CreateUnitWindow supWindow;
	
	private ArrayList<Attack> attacksList;
	private JButton btnNewButton;
	private JButton btnAddCharacter;

	/**
	 * Create the frame.
	 */
	public CreateModelWindow(ArrayList<Model> _modelList, ArrayList<Model> presets, CreateUnitWindow _supWindow) 
	{
		supWindow = _supWindow;
		modelList = _modelList;
		setTitle("Create Model");
		attacksList = new ArrayList<Attack>();
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 400, 450);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		txtName = new JTextField();
		txtName.setBounds(80, 52, 96, 20);
		contentPane.add(txtName);
		txtName.setColumns(10);
		
		JLabel lblName = new JLabel("Name:");
		lblName.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblName.setBounds(4, 52, 76, 20);
		contentPane.add(lblName);
		
		txtMovement = new JSpinner();
		txtMovement.setModel(new SpinnerNumberModel(Integer.valueOf(0), Integer.valueOf(0), null, Integer.valueOf(1)));
		//txtMovement.setColumns(10);
		txtMovement.setBounds(80, 76, 96, 20);
		contentPane.add(txtMovement);
		
		JLabel lblMovement = new JLabel("Movement:");
		lblMovement.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblMovement.setBounds(4, 76, 76, 20);
		contentPane.add(lblMovement);
		
		txtSave = new JSpinner();
		txtSave.setModel(new SpinnerNumberModel(2, 2, 7, 1));
		txtSave.setBounds(80, 124, 96, 20);
		contentPane.add(txtSave);
		
		JLabel lblSave = new JLabel("Save");
		lblSave.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblSave.setBounds(4, 124, 76, 20);
		contentPane.add(lblSave);
		
		JLabel lblToughness = new JLabel("Toughness:");
		lblToughness.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblToughness.setBounds(4, 100, 76, 20);
		contentPane.add(lblToughness);
		
		txtToughness = new JSpinner();
		txtToughness.setModel(new SpinnerNumberModel(Integer.valueOf(0), Integer.valueOf(0), null, Integer.valueOf(1)));
		txtToughness.setBounds(80, 100, 96, 20);
		contentPane.add(txtToughness);
		
		txtInvSave = new JSpinner();
		txtInvSave.setBounds(80, 220, 96, 20);
		contentPane.add(txtInvSave);
		
		JLabel lblWounds = new JLabel("Wounds:");
		lblWounds.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblWounds.setBounds(4, 148, 76, 20);
		contentPane.add(lblWounds);
		
		JLabel lblLeadership = new JLabel("Leadership:");
		lblLeadership.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblLeadership.setBounds(4, 172, 76, 20);
		contentPane.add(lblLeadership);
		
		JLabel lblName_1_1 = new JLabel("Obj Control:");
		lblName_1_1.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblName_1_1.setBounds(4, 196, 76, 20);
		contentPane.add(lblName_1_1);
		
		JLabel lblMovement_1_1 = new JLabel("Inv Save:");
		lblMovement_1_1.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblMovement_1_1.setBounds(4, 220, 76, 20);
		contentPane.add(lblMovement_1_1);
		
		txtObjectiveControl = new JSpinner();
		txtObjectiveControl.setModel(new SpinnerNumberModel(Integer.valueOf(0), Integer.valueOf(0), null, Integer.valueOf(1)));
		txtObjectiveControl.setBounds(80, 196, 96, 20);
		contentPane.add(txtObjectiveControl);
		
		txtLeadership = new JSpinner();
		txtLeadership.setModel(new SpinnerNumberModel(Integer.valueOf(0), Integer.valueOf(0), null, Integer.valueOf(1)));	
		txtLeadership.setBounds(80, 172, 96, 20);
		contentPane.add(txtLeadership);
		
		txtWounds = new JSpinner();
		txtWounds.setModel(new SpinnerNumberModel(Integer.valueOf(0), Integer.valueOf(0), null, Integer.valueOf(1)));
		txtWounds.setBounds(80, 148, 96, 20);
		contentPane.add(txtWounds);
		
		JLabel lblKeywords = new JLabel("Keywords:");
		lblKeywords.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblKeywords.setBounds(4, 244, 76, 20);
		contentPane.add(lblKeywords);
		
		lblKeyWords = new JTextField();
		lblKeyWords.setColumns(10);
		lblKeyWords.setBounds(80, 244, 298, 20);
		contentPane.add(lblKeyWords);
		
		list = new JList();
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setModel(new AbstractListModel() {
			Object[] values = {"Attack List:"};
			public int getSize() {
				return values.length;
			}
			public Object getElementAt(int index) {
				return values[index];
			}
		});
		list.setBounds(186, 54, 192, 186);
		contentPane.add(list);
		
		JButton btnAddAttack = new JButton("Add Attack");
		btnAddAttack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				addAttack();
			}
		});
		btnAddAttack.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		btnAddAttack.setBounds(282, 30, 96, 20);
		contentPane.add(btnAddAttack);
		
		btnNewButton = new JButton("Cancel");
		btnNewButton.setBounds(62, 376, 114, 39);
		contentPane.add(btnNewButton);
		
		btnAddCharacter = new JButton("Add Character");
		btnAddCharacter.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) 
			{
				modelList.add(new Model(
						txtName.getText(),
						(Integer) txtMovement.getValue(),
						(Integer) txtToughness.getValue(),
						(Integer) txtSave.getValue(),
						(Integer) txtWounds.getValue(),
						(Integer) txtLeadership.getValue(),
						(Integer) txtObjectiveControl.getValue(),
						attacksList,
						(Integer) txtInvSave.getValue()));
				supWindow.updateModelList();
				setInvis(true);
			}
		});
		btnAddCharacter.setBounds(186, 376, 114, 39);
		contentPane.add(btnAddCharacter);
		
		String[] presetList = new String[presets.size()];
		for (int i = 0; i < presets.size(); i++)
		{
			presetList[i] = presets.get(i).toString();
		}
		
		
		JList listPresets = new JList();
		listPresets.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				if (listPresets.isSelectionEmpty())
				{
					return;
				}
				String name = (String) listPresets.getSelectedValue();
				for (int i = 0; i < presets.size(); i++)
				{
					if (presets.get(i).name.equals(name))
					{
						Model preset = presets.get(i);
						txtName.setText(preset.name);
						txtMovement.setValue(preset.movement);
						txtToughness.setValue(preset.toughness);
						txtSave.setValue(preset.save);
						txtWounds.setValue(preset.wounds);
						txtLeadership.setValue(preset.leadership);
						txtObjectiveControl.setValue(preset.objectiveControl);
						txtInvSave.setValue(preset.invSave);
						attacksList = preset.attackList;
						updateAttackList();
					}
				}
			}
		});
		listPresets.setModel(new AbstractListModel() {
			String[] values = presetList;
			public int getSize() {
				return values.length;
			}
			public Object getElementAt(int index) {
				return values[index];
			}
		});
		listPresets.setLayoutOrientation(JList.VERTICAL_WRAP);
		listPresets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listPresets.setBounds(4, 275, 374, 100);
		contentPane.add(listPresets);
	}
	public void setInvis(boolean trans)
	{
		setVisible(!trans);
	}
	

	
	public void addAttack()
	{
		String name = JOptionPane.showInputDialog(null, "Name:", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (name == null)
			return;
		String range = JOptionPane.showInputDialog(null, "Range (0 for Melee):", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (range == null)
			return;
		String attacks = JOptionPane.showInputDialog(null, "Attacks:", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (attacks == null)
			return;
		String bs = JOptionPane.showInputDialog(null, "BS/WS:", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (bs == null)
			return;
		String strength = JOptionPane.showInputDialog(null, "Strength:", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (strength == null)
			return;
		String ap = JOptionPane.showInputDialog(null, "AP:", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (ap == null)
			return;
		String damage = JOptionPane.showInputDialog(null, "Damage:", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (damage == null)
			return;
		String keywords = JOptionPane.showInputDialog(null, "Keywords (Torrent, Melta, etc.):", "Create Attack", JOptionPane.PLAIN_MESSAGE);
		if (keywords == null)
			keywords = " ";
		attacksList.add(new Attack(name, Integer.parseInt(range), Integer.parseInt(attacks), Integer.parseInt(bs), Integer.parseInt(strength), Integer.parseInt(keywords), damage, keywords));
		//list.add("Words", list);
		
		updateAttackList();
	}
	public void updateAttackList()
	{
		String[] names = new String[attacksList.size()];
		for (int i = 0; i < attacksList.size(); i++)
		{
			names[i] = attacksList.get(i).name;
		}
		
		list.setModel(new AbstractListModel() {
			String[] values = names;
			public int getSize() {
				return values.length;
			}
			public Object getElementAt(int index) {
				return values[index];
			}
		});
	}
}
