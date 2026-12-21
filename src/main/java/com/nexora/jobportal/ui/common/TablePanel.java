package com.nexora.jobportal.ui.common;

import java.awt.CardLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.nexora.jobportal.util.Theme;

public class TablePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String CARD_TABLE = "table";
    private static final String CARD_EMPTY = "empty";

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel empty = new JLabel("", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();

    public TablePanel(String name, String... columns) {
        setLayout(cards);
        model = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setFont(Theme.NORMAL_FONT);
        table.setRowHeight(28);
        table.setGridColor(Theme.GREY);
        table.setSelectionBackground(Theme.GREY);
        table.setSelectionForeground(Theme.BLACK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(Theme.NORMAL_FONT.deriveFont(java.awt.Font.BOLD));
        table.getTableHeader().setBackground(Theme.GREY);
        table.getTableHeader().setForeground(Theme.BLACK);
        UiKit.describe(table, name, "Table of " + name);

        empty.setFont(Theme.NORMAL_FONT);
        empty.setForeground(Theme.DARK_GREY);

        add(new JScrollPane(table), CARD_TABLE);
        add(empty, CARD_EMPTY);
        showEmpty("Nothing to show yet");
    }

    public void setRows(List<Object[]> rows, String emptyHint) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
        if (rows.isEmpty()) {
            showEmpty(emptyHint);
        } else {
            cards.show(this, CARD_TABLE);
        }
    }

    public void showEmpty(String hint) {
        empty.setText("<html><div style='text-align:center'><b>No data found</b><br>"
                + hint + "</div></html>");
        cards.show(this, CARD_EMPTY);
    }

    public int selectedRow() {
        return table.getSelectedRow();
    }
}
