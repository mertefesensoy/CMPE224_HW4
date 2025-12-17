import PyPDF2
import sys

try:
    # Open the PDF file
    with open('CMPE224-343 Homework4.pdf', 'rb') as pdf_file:
        # Create PDF reader object
        pdf_reader = PyPDF2.PdfReader(pdf_file)
        
        # Get number of pages
        num_pages = len(pdf_reader.pages)
        print(f"Total pages: {num_pages}\n")
        print("="*80)
        
        # Extract text from all pages
        full_text = ""
        for page_num in range(num_pages):
            page = pdf_reader.pages[page_num]
            text = page.extract_text()
            full_text += text
            print(f"\n--- PAGE {page_num + 1} ---\n")
            print(text)
            print("\n" + "="*80)
        
        # Save to file for reference
        with open('homework_requirements.txt', 'w', encoding='utf-8') as output:
            output.write(full_text)
        
        print("\n\nText extracted and saved to homework_requirements.txt")
        
except Exception as e:
    print(f"Error: {e}")
    import traceback
    traceback.print_exc()
