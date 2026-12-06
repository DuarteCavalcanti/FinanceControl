package ui;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class MainFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MainFrame frame = new MainFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public MainFrame() {
		setTitle("FinanceControl");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1100, 650);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(16, 20, 22));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		JPanel painelMenu = new JPanel();
		painelMenu.setLayout(
			    new javax.swing.BoxLayout(
			        painelMenu,
			        javax.swing.BoxLayout.Y_AXIS
			    )
			);

		painelMenu.setBackground(new java.awt.Color(17, 21, 23));

		painelMenu.setPreferredSize(new java.awt.Dimension(150, 0));

		painelMenu.setBorder(
		    javax.swing.BorderFactory.createMatteBorder(
		        0, 0, 0, 1, new java.awt.Color(40, 44, 46)
		    )
		);

		contentPane.add(painelMenu, java.awt.BorderLayout.WEST);
		
		OverviewPanel overviewPanel = new OverviewPanel();

		contentPane.add(
		    overviewPanel,
		    java.awt.BorderLayout.CENTER
		);
		
		MonthSelectorPanel monthSelectorPanel =
		        new MonthSelectorPanel();

		contentPane.add(
		    monthSelectorPanel,
		    java.awt.BorderLayout.NORTH
		);
		
		JLabel lblNewLabel = new JLabel("MAIN");
		lblNewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
		painelMenu.add(lblNewLabel);
		
		JButton btnNewButton = new JButton("Overview");
		btnNewButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btnNewButton.setForeground(new Color(190, 220, 85));
		btnNewButton.setBackground(new Color(42, 54, 20));
		painelMenu.add(btnNewButton);
		
		JLabel lblNewLabel_1 = new JLabel("ANALYSIS");
		lblNewLabel_1.setFont(new Font("Segoe UI", Font.PLAIN, 10));
		painelMenu.add(lblNewLabel_1);
		
		JButton btnPerformanceButton = new JButton("Performance");
		btnPerformanceButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btnPerformanceButton.setForeground(new Color(175, 183, 188));
		btnPerformanceButton.setBackground(new Color(17, 21, 23));
		painelMenu.add(btnPerformanceButton);
		
		JButton btnNewButton_2 = new JButton("Investments");
		btnNewButton_2.setForeground(new Color(175, 183, 188));
		btnNewButton_2.setBackground(new Color(17, 21, 23));
		painelMenu.add(btnNewButton_2);
		
		JButton btnNewButton_3 = new JButton("Cost of living");
		btnNewButton_3.setForeground(new Color(175, 183, 188));
		btnNewButton_3.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		btnNewButton_3.setBackground(new Color(17, 21, 23));
		painelMenu.add(btnNewButton_3);

	}

}
