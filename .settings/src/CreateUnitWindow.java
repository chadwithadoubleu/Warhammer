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

public class CreateUnitWindow extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtName;
	private JSpinner txtModelCount;
	private JTextField txtKeywords;
	private JList list;
	private Unit unit;
	public ArrayList<Model> modelList;
	public ArrayList<Model> presets;
	
	private JButton btnNewButton;
	private JButton btnAddUnit;

	/**
	 * Create the frame.
	 */
	public CreateUnitWindow(ArrayList<Model> _presets) 
	{
		unit = null;
		modelList = new ArrayList<Model>();
		presets = _presets;
		setTitle("Create Unit");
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
		
		txtModelCount = new JSpinner();
		txtModelCount.setModel(new SpinnerNumberModel(Integer.valueOf(0), Integer.valueOf(0), null, Integer.valueOf(1)));
		//txtMovement.setColumns(10);
		txtModelCount.setBounds(80, 76, 96, 20);
		contentPane.add(txtModelCount);
		
		JLabel lblMovement = new JLabel("Model Count:");
		lblMovement.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblMovement.setBounds(4, 76, 76, 20);
		contentPane.add(lblMovement);
		
		JLabel lblKeywords = new JLabel("Keywords:");
		lblKeywords.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		lblKeywords.setBounds(4, 244, 76, 20);
		contentPane.add(lblKeywords);
		
		txtKeywords = new JTextField();
		txtKeywords.setColumns(10);
		txtKeywords.setBounds(80, 244, 298, 20);
		contentPane.add(txtKeywords);
		
		list = new JList();
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setModel(new AbstractListModel() {
			Object[] values = {"Model List:"};
			public int getSize() {
				return values.length;
			}
			public Object getElementAt(int index) {
				return values[index];
			}
		});
		list.setBounds(186, 54, 192, 186);
		contentPane.add(list);
		
		JButton btnAddModel = new JButton("Add Model");
		btnAddModel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				addModel();
			}
		});
		btnAddModel.setFont(new Font("Bookman Old Style", Font.PLAIN, 11));
		btnAddModel.setBounds(282, 30, 96, 20);
		contentPane.add(btnAddModel);
		
		btnNewButton = new JButton("Cancel");
		btnNewButton.setBounds(62, 376, 114, 39);
		contentPane.add(btnNewButton);
		
		btnAddUnit = new JButton("Add Unit");
		btnAddUnit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) 
			{
				ArrayList<int[]> coordinates = new ArrayList<int[]>();
				for (int i = 0; i < modelList.size(); i++)
				{
					coordinates.add(new int[2]);
				}
				unit = new Unit(modelList,coordinates);
				setInvis(true);
			}
		});
		btnAddUnit.setBounds(186, 376, 114, 39);
		contentPane.add(btnAddUnit);
		
		/*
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
						txtModelCount.setValue(preset.movement);
						txtToughness.setValue(preset.toughness);
						txtSave.setValue(preset.save);
						txtWounds.setValue(preset.wounds);
						txtLeadership.setValue(preset.leadership);
						txtObjectiveControl.setValue(preset.objectiveControl);
						attacksList = preset.attacks;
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
		contentPane.add(listPresets);*/
	}
	public void setInvis(boolean trans)
	{
		setVisible(!trans);
	}
	
	public void addModel()
	{
		CreateModelWindow window = new CreateModelWindow(modelList,presets,this);
		window.setVisible(true);
		/*while (window.isVisible())
		{
			try {
				Thread.sleep(200);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}*/
	}
	public void updateModelList()
	{
		String[] names = new String[modelList.size()];
		for (int i = 0; i < names.length; i++)
		{
			names[i] = modelList.get(i).name;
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
	public Unit getUnit()
	{
		return unit;
	}
}
