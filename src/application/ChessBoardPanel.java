
package application;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import chess.ChessException;
import chess.ChessMatch;
import chess.ChessPiece;
import chess.ChessPosition;
import chess.pieces.Bishop;
import chess.pieces.King;
import chess.pieces.Knigth;
import chess.pieces.Pawn;
import chess.pieces.Queen;
import chess.pieces.Rook;

public class ChessBoardPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
	private static final Color DARK_SQUARE = new Color(181, 136, 99);
	private static final Color SELECTED_SQUARE = new Color(246, 246, 105);
	private static final Color POSSIBLE_MOVE = new Color(120, 190, 100);

	private JButton[][] squares = new JButton[8][8];

	private ChessMatch chessMatch;
	private ImageIcon lulaKingIcon;
	private ImageIcon bolsonaroKingIcon;
	private ImageIcon janjaQueenIcon;
	private ImageIcon michelleQueenIcon;
	// Imagens dos cavalos políticos
	private ImageIcon dilmaKnightIcon;
	private ImageIcon eduardoKnightIcon;
	
	// Imagens das torres políticas
	private ImageIcon alckminRookIcon;
	private ImageIcon tarcisioRookIcon;

	private ChessPosition selectedPosition;
	private boolean[][] possibleMoves;

	public ChessBoardPanel() {
		this(new ChessMatch());
	}

	public ChessBoardPanel(ChessMatch chessMatch) {

		this.chessMatch = chessMatch;
		// Identifica cada torre pela posição inicial
		ChessPiece[][] pieces = chessMatch.getPieces();

		
		URL imageURL = getClass().getResource("/images/rei-lula.png");

		if (imageURL != null) {
			ImageIcon originalIcon = new ImageIcon(imageURL);

			Image scaledImage = originalIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);

			lulaKingIcon = new ImageIcon(scaledImage);
		}

		// Carrega a imagem do Rei Bolsonaro
		URL bolsonaroURL = getClass().getResource("/images/rei-bolsonaro.png");

		if (bolsonaroURL != null) {
			ImageIcon originalIcon = new ImageIcon(bolsonaroURL);

			Image scaledImage = originalIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);

			bolsonaroKingIcon = new ImageIcon(scaledImage);
		}
		// Carrega a imagem da Rainha Janja
		URL janjaURL = getClass().getResource("/images/rainha-janja.png");

		if (janjaURL != null) {
			ImageIcon originalIcon = new ImageIcon(janjaURL);

			Image scaledImage = originalIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);

			janjaQueenIcon = new ImageIcon(scaledImage);
		}
		// Carrega a imagem da Rainha Michelle
		URL michelleURL = getClass().getResource("/images/rainha-michelle.png");

		if (michelleURL != null) {
			ImageIcon originalIcon = new ImageIcon(michelleURL);

			Image scaledImage = originalIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);

			michelleQueenIcon = new ImageIcon(scaledImage);
		}
		// Carrega a imagem do Cavalo Dilma
		dilmaKnightIcon = loadPieceImage("/images/cavalo-dilma.png");

		// Carrega a imagem do Cavalo Eduardo Bolsonaro
		eduardoKnightIcon = loadPieceImage("/images/cavalo-eduardo.png");
		// Carrega a imagem da Torre Alckmin
		alckminRookIcon = loadPieceImage("/images/torre-alckmin.png");

		// Carrega a imagem da Torre Tarcísio
		tarcisioRookIcon = loadPieceImage("/images/torre-tarcisio.png");

		setLayout(new GridLayout(8, 8));

		setLayout(new GridLayout(8, 8));
		setPreferredSize(new Dimension(600, 600));

		for (int row = 0; row < 8; row++) {

			for (int col = 0; col < 8; col++) {

				JButton square = new JButton();

				square.setBackground(getSquareColor(row, col));
				square.setFont(new Font("Serif", Font.PLAIN, 42));
				square.setFocusPainted(false);
				square.setBorder(BorderFactory.createLineBorder(new Color(80, 60, 40), 1));

				final int selectedRow = row;
				final int selectedCol = col;

				square.addActionListener((ActionEvent e) -> {
					handleSquareClick(selectedRow, selectedCol);
				});

				squares[row][col] = square;

				add(square);
			}
		}

		updateBoard();
	}
	// Método para carregar e redimensionar imagens das peças
	private ImageIcon loadPieceImage(String path) {

	    URL imageURL = getClass().getResource(path);

	    if (imageURL == null) {
	        return null;
	    }

	    ImageIcon originalIcon = new ImageIcon(imageURL);

	    Image scaledImage = originalIcon.getImage().getScaledInstance(
	        80, 80, Image.SCALE_SMOOTH
	    );

	    return new ImageIcon(scaledImage);
	}

	private Color getSquareColor(int row, int col) {

		if ((row + col) % 2 == 0) {
			return LIGHT_SQUARE;
		}

		return DARK_SQUARE;
	}

	private void handleSquareClick(int row, int col) {

		ChessPosition clickedPosition = new ChessPosition((char) ('a' + col), 8 - row);
		System.out.println("Clique na posição: " + clickedPosition);
		// Se já existe uma peça selecionada, tenta movimentá-la.
		if (selectedPosition != null && possibleMoves != null && possibleMoves[row][col]) {
			
			try {

				chessMatch.performChessMove(selectedPosition, clickedPosition);

				selectedPosition = null;
				possibleMoves = null;

				updateBoard();

			} catch (ChessException | IllegalStateException e) {

				JOptionPane.showMessageDialog(this, e.getMessage(), "Movimento inválido", JOptionPane.WARNING_MESSAGE);

				selectedPosition = null;
				possibleMoves = null;

				updateBoard();
			}

			return;
		}

		// Tenta selecionar uma peça.
		try {

			possibleMoves = chessMatch.possibleMoves(clickedPosition);

			selectedPosition = clickedPosition;

			updateBoard();

		} catch (ChessException | IllegalStateException e) {

			selectedPosition = null;
			possibleMoves = null;

			updateBoard();
		}
	}

	// Atualiza o tabuleiro
	public void updateBoard() {

		ChessPiece[][] pieces = chessMatch.getPieces();

		for (int row = 0; row < 8; row++) {

			for (int col = 0; col < 8; col++) {

				ChessPiece piece = pieces[row][col];

				// Restaura a cor original da casa
				squares[row][col].setBackground(getSquareColor(row, col));

				if (piece == null) {

					squares[row][col].setText("");
					squares[row][col].setIcon(null);

				} else if (piece instanceof King && piece.getColor() == chess.Color.WHITE && lulaKingIcon != null) {

					// Exibe o Rei Lula
					squares[row][col].setText("");
					squares[row][col].setIcon(lulaKingIcon);

				} else if (piece instanceof King && piece.getColor() == chess.Color.BLACK
						&& bolsonaroKingIcon != null) {

					// Exibe o Rei Bolsonaro
					squares[row][col].setText("");
					squares[row][col].setIcon(bolsonaroKingIcon);

				} else if (piece instanceof Queen && piece.getColor() == chess.Color.WHITE && janjaQueenIcon != null) {

					// Exibe a Rainha Janja
					squares[row][col].setText("");
					squares[row][col].setIcon(janjaQueenIcon);

				} else if (piece instanceof Queen && piece.getColor() == chess.Color.BLACK
						&& michelleQueenIcon != null) {

					// Exibe a Rainha Michelle
					squares[row][col].setText("");
					squares[row][col].setIcon(michelleQueenIcon);

				} else if (piece instanceof Knigth
				        && piece.getColor() == chess.Color.WHITE
				        && dilmaKnightIcon != null) {

				    // Exibe Dilma nas duas casas dos cavalos brancos
				    squares[row][col].setText("");
				    squares[row][col].setIcon(dilmaKnightIcon);

				} else if (piece instanceof Knigth
				        && piece.getColor() == chess.Color.BLACK
				        && eduardoKnightIcon != null) {

				    // Exibe Eduardo Bolsonaro nos dois cavalos pretos
				    squares[row][col].setText("");
				    squares[row][col].setIcon(eduardoKnightIcon);
				}else if (piece instanceof Rook
				        && piece.getColor() == chess.Color.WHITE
				        && alckminRookIcon != null) {

				    // Exibe Alckmin nas duas torres brancas
				    squares[row][col].setText("");
				    squares[row][col].setIcon(alckminRookIcon);

				} else if (piece instanceof Rook
				        && piece.getColor() == chess.Color.BLACK
				        && tarcisioRookIcon != null) {

				    // Exibe Tarcísio nas duas torres pretas
				    squares[row][col].setText("");
				    squares[row][col].setIcon(tarcisioRookIcon);

				} else {

				    // Exibe as demais peças
				    squares[row][col].setIcon(null);
				    squares[row][col].setText(getPieceSymbol(piece));
				}

				// Destaca os movimentos possíveis
				if (possibleMoves != null && possibleMoves[row][col]) {
				    squares[row][col].setBackground(POSSIBLE_MOVE);
				}
				// Destaca a peça selecionada
				if (selectedPosition != null && 8 - selectedPosition.getRow() == row
						&& selectedPosition.getColumn() - 'a' == col) {

					squares[row][col].setBackground(SELECTED_SQUARE);
				}
			}
		}
	}

	private String getPieceSymbol(ChessPiece piece) {

		boolean white = piece.getColor() == chess.Color.WHITE;

		if (piece instanceof King) {
			return white ? "♔" : "♚";
		}

		if (piece instanceof Queen) {
			return white ? "♕" : "♛";
		}

		if (piece instanceof Rook) {
			return white ? "♖" : "♜";
		}

		if (piece instanceof Bishop) {
			return white ? "♗" : "♝";
		}

		if (piece instanceof Knigth) {
			return white ? "♘" : "♞";
		}

		if (piece instanceof Pawn) {
			return white ? "♙" : "♟";
		}

		return "";
	}
}
