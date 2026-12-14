package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;

public class InvestmentsPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Font SECTION_FONT = new Font("Inter", Font.BOLD, 26);
    private static final Font SMALL_FONT = new Font("Inter", Font.PLAIN, 14);
    private final SummaryCardPanel monthlyCard = new SummaryCardPanel(
        "Monthly investments", "", "/icons_summarycards/InvestmentIIcon.png");
    private final SummaryCardPanel shareCard = new SummaryCardPanel(
        "Share of income", "", "/icons_summarycards/IncomeIcon.png");
    private final JPanel sections = UiStyle.panel(new BorderLayout(0, 18));
    private final JPanel destinationSection;

    public InvestmentsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        sections.add(createSummary(), BorderLayout.NORTH);

        destinationSection = createDestinationSection();
        JPanel details = UiStyle.panel(new BorderLayout(0, 16));
        details.add(destinationSection, BorderLayout.NORTH);
        details.add(createHistorySection(), BorderLayout.CENTER);
        sections.add(details, BorderLayout.CENTER);

        add(sections, BorderLayout.CENTER);
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int width = Math.min(sections.getWidth(), 1280);
        int height = sections.getHeight();
        int top = sections.getY();
        int destinationHeight = 142;
        if (height > 760) {
            height = 720;
            top += 40;
            destinationHeight = 192;
        }
        if (destinationSection.getPreferredSize().height != destinationHeight) {
            destinationSection.setPreferredSize(new Dimension(0, destinationHeight));
        }
        sections.setBounds((getWidth() - width) / 2, top, width, height);
    }

    private JPanel createSummary() {
        JLabel title = UiStyle.label("Investments", new Font("Inter", Font.BOLD, 38), UiStyle.TEXT);

        JPanel cards = UiStyle.panel(new GridLayout(1, 3, 18, 0));
        cards.setPreferredSize(new Dimension(0, 96));
        monthlyCard.setAmountText("R$ 0,00");
        shareCard.setAmountText("0.0%");
        String coinIconPath = "/icons_summarycards/InvestmentsCoinIcon.png";
        if (getClass().getResource(coinIconPath) == null) {
            coinIconPath = null;
        }

        SummaryCardPanel countCard = new SummaryCardPanel("Investments made", "", coinIconPath);
        countCard.setAmountText("0");
        cards.add(monthlyCard);
        cards.add(shareCard);
        cards.add(countCard);

        JPanel summary = UiStyle.panel(new BorderLayout(0, 18));
        summary.add(title, BorderLayout.NORTH);
        summary.add(cards, BorderLayout.CENTER);
        return summary;
    }

    private JPanel createDestinationSection() {
        RoundedPanel section = new RoundedPanel(new BorderLayout(0, 10),
            UiStyle.BACKGROUND, UiStyle.BORDER, 30);
        section.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JPanel heading = UiStyle.panel(new BorderLayout(0, 4));
        heading.add(UiStyle.label("Investment by destination", SECTION_FONT, UiStyle.TEXT),
            BorderLayout.NORTH);
        JLabel subtitle = UiStyle.label("Distribution of investments by destination.",
            UiStyle.BODY, UiStyle.MUTED);
        heading.add(subtitle, BorderLayout.CENTER);
        section.add(heading, BorderLayout.NORTH);

        JLabel empty = UiStyle.label("Your activity for this month will appear here.",
            UiStyle.BODY, UiStyle.MUTED);
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        section.add(empty, BorderLayout.CENTER);
        return section;
    }

    private JPanel createHistorySection() {
        RoundedPanel section = new RoundedPanel(new BorderLayout(0, 8),
            UiStyle.BACKGROUND, UiStyle.BORDER, 30);
        section.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        section.add(UiStyle.label("Investments history", SECTION_FONT, UiStyle.TEXT),
            BorderLayout.NORTH);

        TransactionTableModel historyModel = new TransactionTableModel();
        historyModel.setColumnCount(4);
        JTable history = new JTable(historyModel);
        history.setFont(SMALL_FONT);
        history.setForeground(UiStyle.TEXT);
        history.setBackground(UiStyle.BACKGROUND);
        history.setSelectionForeground(UiStyle.TEXT);
        history.setSelectionBackground(UiStyle.SELECTED);
        history.setFillsViewportHeight(true);
        history.setShowGrid(false);
        history.setRowHeight(26);
        history.getTableHeader().setReorderingAllowed(false);
        history.getTableHeader().setDefaultRenderer(new TransactionHeaderRenderer());
        JScrollPane scroll = new JScrollPane(history);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(UiStyle.BACKGROUND);
        scroll.getViewport().setBackground(UiStyle.BACKGROUND);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setColumnHeaderView(history.getTableHeader());
        section.add(scroll, BorderLayout.CENTER);

        return section;
    }
}
