package CommonUtilities;

import java.io.FileInputStream;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ReadDataExcel {

	InputStream fileInputStream;
	static Workbook myWorkBook;

	protected static final Logger log = LogManager.getLogger(ReadDataExcel.class);

	public ReadDataExcel(String fileName) {
		try {
			fileInputStream = new FileInputStream(fileName);
			new WorkbookFactory();
			myWorkBook = WorkbookFactory.create(fileInputStream);
			System.out.println(" Excel file loaded: " + fileName);
		} catch (Exception e) {
			System.out.println(e);
		}
	}
	/**
	 * 
	 * @param mySheet
	 * @param locatorarray
	 * @param cells
	 */
	public static void addColumnValue(Sheet mySheet,ArrayList<String> locatorarray, int cells) {
		Row row = mySheet.getRow(0);
		locatorarray.clear();
		for (int c = 0; c < cells; c++) {
			@SuppressWarnings("deprecation")
			Cell cell = row.getCell((short) c);
			if (cell != null) {
				locatorarray.add(cell.getStringCellValue());
			}
		}
	}

	@SuppressWarnings("unused")
	public static int findCol(Sheet mySheet, String testcol, int cells, int rows) {
		for (int i = 0; i < rows; i++) {
			Row rowvalue = mySheet.getRow(i);
			for (int j = 0; j < cells; j++) {
				// @SuppressWarnings("deprecation")
				Cell cell = rowvalue.getCell((short) j);
				if (cell.toString().equals(testcol)) {
					return j;
				}
			}
			break;
		}
		return 0;
	}

	public static int findTotalNumberOfRows(String sheet) {
		Sheet mySheet = myWorkBook.getSheet(sheet);
		int rows = mySheet.getPhysicalNumberOfRows();
		return rows;
	}

	public int getNumberOfRow(String sheet, String testcasename) {		
		Sheet mySheet = myWorkBook.getSheet(sheet);
		int i=0;
		int sheetindex = myWorkBook.getSheetIndex(mySheet);
		@SuppressWarnings("unused")
		String sheetName = myWorkBook.getSheetName(sheetindex);
		int rows = mySheet.getPhysicalNumberOfRows();
		int cells = mySheet.getRow(0).getPhysicalNumberOfCells();
		for (int r = 1; r <= rows; r++) {
			Row rowvalue = mySheet.getRow(r);
			if (rowvalue != null) {
				Cell cell = rowvalue.getCell((short) 0);
				if (cell != null) { // Add null check for the cell
					if (cell.toString().equals(testcasename)) {
						i++;
					}
				} else {
//					log.warn("Cell is null at row: " + r);
				}
			}
		}
		return i;
	}
	
//	public Object [][] readObjectArray(String sheet, String testcasename) {
//
//		Object [][] array=new Object[getNumberOfRow(sheet,testcasename)][2];
////		Object [][] array=new Object[2][2];
//		System.out.println("Number of Test Cases :" + array.length);
////		log.info(("Number of Test Cases :" + array.length));
//		int i=0;
//		Sheet mySheet = myWorkBook.getSheet(sheet);
//		System.out.println(mySheet+"666666666666666666666");
//		int sheetindex = myWorkBook.getSheetIndex(mySheet);
////		@SuppressWarnings("unused")
//		String sheetName = myWorkBook.getSheetName(sheetindex);
//		System.out.println(sheetName+"0000000000000000000000000");
//		int rows = mySheet.getPhysicalNumberOfRows();
//
//		int cells = mySheet.getRow(0).getPhysicalNumberOfCells();
//		System.out.println(rows + " " + cells);
//		for (int r = 1; r <= rows; r++) {
//			Row rowvalue = mySheet.getRow(r);
//			System.out.println(rowvalue+"_____________________");
//			if (rowvalue != null) {
//				Cell cell = rowvalue.getCell((short) 0);
//				System.out.println(cell+"11111111111111111111111");
//				System.out.println(cell.toString());
//				if (cell.toString().equals(testcasename)) {
//
//					array[i][0]=rowvalue.getCell((short) 4).toString();
//					array[i][1]=readByRowIndex(sheetName, r);
//
//					i++;
//				}
//			}
//		}
//		return array;
//	}
public Object[][] readObjectArray(String sheet, String testcasename) {
	Object[][] array = new Object[getNumberOfRow(sheet, testcasename)][2];
	int i = 0;
	Sheet mySheet = myWorkBook.getSheet(sheet);
	int rows = mySheet.getPhysicalNumberOfRows();

	for (int r = 1; r <= rows; r++) {
		Row rowvalue = mySheet.getRow(r);

		if (rowvalue != null) {
			Cell cell = rowvalue.getCell((short) 0);

			if (cell != null && cell.toString().equals(testcasename)) {
				array[i][0] = rowvalue.getCell((short) 4).toString();
				array[i][1] = readByRowIndex(sheet, r);
				i++;
			} else if (cell == null) {
//				log.warn("Cell is null at row: " + r);
			}
		} else {
//			log.warn("Row is null at index: " + r);
		}
	}

	return array;
}


	@SuppressWarnings("deprecation")
	public Map<String, String> readByTestCaseName(String sheet,
			String testcasename) {
		Map<String, String> map = new HashMap<String, String>();

		String dataString = "";
		ArrayList<String> locatorarray = new ArrayList<String>();
		try {
			log.info("Reading excel file Using TestCaseName");
			Sheet mySheet = myWorkBook.getSheet(sheet);
			int sheetindex = myWorkBook.getSheetIndex(mySheet);
			@SuppressWarnings("unused")
			String sheetName = myWorkBook.getSheetName(sheetindex);
			int rows = mySheet.getPhysicalNumberOfRows();
			int cells = mySheet.getRow(0).getPhysicalNumberOfCells();
			addColumnValue(mySheet, locatorarray, cells);
			for (int r = 1; r <= rows; r++) {
				Row rowvalue = mySheet.getRow(r);
				if (rowvalue != null) {
					Cell cell = rowvalue.getCell((short) 0);
					if (cell.toString().equals(testcasename)) {
						for (int c = 1; c < cells; c++) {
							cell = rowvalue.getCell((short) c);
							if (cell != null) {
								if (cell.getCellType() == 0) {
//									map.put(locatorarray.get(c).toString(),
//											Double.toString(cell.getNumericCellValue()));									
//									dataString = dataString + ":"
//											+ locatorarray.get(c).toString()
//											+ "=" + cell.getNumericCellValue();

								 if(DateUtil.isCellDateFormatted(cell)) {
									 
									DateFormat df = new SimpleDateFormat("dd-MMM-yy");
					                Date date = cell.getDateCellValue();
					                map.put(locatorarray.get(c).toString(),
					                		df.format(date));
					                dataString = df.format(date) + ":"
											+ locatorarray.get(c).toString()
											+ "=" + cell.getDateCellValue();

								 }
								}
								else {
									map.put(locatorarray.get(c).toString(),
											cell.getStringCellValue());
									dataString = dataString + ":"
											+ locatorarray.get(c).toString()
											+ "=" + cell.getStringCellValue();

								}
							}
						}
						break;
					}
				}
			}
			if (dataString != "") {
				dataString = dataString.substring(1);

			}
		} catch (Exception e) {
			log.info("Exception occured");
			e.printStackTrace();
		}
		return map;
	}

	@SuppressWarnings("deprecation")
	public static Map<String, String> readByRowIndex(String sheet, int testrow) {
		Map<String, String> map = new HashMap<String, String>();
//		log.info("Reading excel file Using Row Value");
		String dataString = "";
		ArrayList<String> locatorarray = new ArrayList<String>();
		try {
			Sheet mySheet = myWorkBook.getSheet(sheet);
			int sheetindex = myWorkBook.getSheetIndex(mySheet);
			@SuppressWarnings("unused")
			String sheetName = myWorkBook.getSheetName(sheetindex);
			int rows = mySheet.getPhysicalNumberOfRows();
			int cells = mySheet.getRow(0).getPhysicalNumberOfCells();
			addColumnValue(mySheet, locatorarray, cells);
			for (int r = 1; r <= rows; r++) {
				Row rowvalue = mySheet.getRow(r);
				if (rowvalue != null) {
					Cell cell = rowvalue.getCell((short) 0);
					if (r == testrow) {
						for (int c = 1; c < cells; c++) {
							cell = rowvalue.getCell((short) c);
							if (cell != null) {
								if (cell.getCellType() == 0) {
//									map.put(locatorarray.get(c).toString(),
//											Double.toString(cell.getNumericCellValue()));									
//									dataString = dataString + ":"
//											+ locatorarray.get(c).toString()
//											+ "=" + cell.getNumericCellValue();

								 if(DateUtil.isCellDateFormatted(cell)) {
									 
									DateFormat df = new SimpleDateFormat("dd-MMM-yy");
					                Date date = cell.getDateCellValue();
					                map.put(locatorarray.get(c).toString(),
					                		df.format(date));
					                dataString = df.format(date) + ":"
											+ locatorarray.get(c).toString()
											+ "=" + cell.getDateCellValue();

								 }
								}
								else {
									map.put(locatorarray.get(c).toString(),
											cell.getStringCellValue());
									dataString = dataString + ":"
											+ locatorarray.get(c).toString()
											+ "=" + cell.getStringCellValue();

								}
							}
						}
						break;
					}
				}
			}
			if (dataString != "") {
				dataString = dataString.substring(1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return map;
	}

	@SuppressWarnings("deprecation")
	public String readByRowIIndexColName(String sheet, int testrow,
			String testcolname) {
		log.info("Reading excel file Using Row Value and column Name");
		String dataString = "";
		ArrayList<String> locatorarray = new ArrayList<String>();
		try {
			Sheet mySheet = myWorkBook.getSheet(sheet);
			int sheetindex = myWorkBook.getSheetIndex(mySheet);
			@SuppressWarnings("unused")
			String sheetName = myWorkBook.getSheetName(sheetindex);
			int rows = mySheet.getPhysicalNumberOfRows();
			int cells = mySheet.getRow(0).getPhysicalNumberOfCells();
			addColumnValue(mySheet, locatorarray, cells);
			int colnr = findCol(mySheet, testcolname, cells, rows);
			for (int r = 1; r <= rows; r++) {
				Row rowvalue = mySheet.getRow(r);
				if (rowvalue != null) {
					Cell cell = rowvalue.getCell((short) 0);
					if (r == testrow) {
						for (int c = 1; c < cells; c++) {
							cell = rowvalue.getCell((short) c);
							if (c == colnr) {
								if (cell != null) {
									if (cell.getCellType() == 0) {
										dataString = dataString
												+ ":"
												+ locatorarray.get(c)
														.toString() + "="
												+ cell.getNumericCellValue();
									} 
									else {
										dataString = dataString
												+ ":"
												+ locatorarray.get(c)
														.toString() + "="
												+ cell.getStringCellValue();
									}
								}
							}
						}
						break;
					}
				}
			}
			if (dataString != "") {
				dataString = dataString.substring(1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dataString;
	}

	@SuppressWarnings("deprecation")
	public String readByRowColIndex(String sheet, int testrow, int testcol) {
		String dataString = "";
		log.info("Reading excel file Using Row Value and column value");
		ArrayList<String> locatorarray = new ArrayList<String>();
		try {
			Sheet mySheet = myWorkBook.getSheet(sheet);
			int sheetindex = myWorkBook.getSheetIndex(mySheet);
			@SuppressWarnings("unused")
			String sheetName = myWorkBook.getSheetName(sheetindex);
			int rows = mySheet.getPhysicalNumberOfRows();
			int cells = mySheet.getRow(0).getPhysicalNumberOfCells();
			addColumnValue(mySheet, locatorarray, cells);
			for (int r = 1; r <= rows; r++) {
				Row rowvalue = mySheet.getRow(r);
				if (rowvalue != null) {
					Cell cell = rowvalue.getCell((short) 0);
					if (r == testrow) {
						for (int c = 1; c < cells; c++) {
							cell = rowvalue.getCell((short) c);
							if (c == testcol) {
								if (cell != null) {
									if (cell.getCellType() == 0) {
										dataString = dataString
												+ ":"
												+ locatorarray.get(c)
														.toString() + "="
												+ cell.getNumericCellValue();
									} 
									else {
										dataString = dataString
												+ ":"
												+ locatorarray.get(c)
														.toString() + "="
												+ cell.getStringCellValue();
									}
								}
							}
						}
						break;
					}
				}
			}
			if (dataString != "") {
				dataString = dataString.substring(1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dataString;
	}

}
