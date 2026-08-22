from pptx import Presentation
from pptx.util import Inches, Pt, Emu

prs = Presentation(r"c:\Users\Administrator\IdeaProjects\CNC-DMS\CNC-DMS_システム機能概要.pptx")

slide_w = prs.slide_width  # EMU  
slide_h = prs.slide_height

print(f"Slide size: {slide_w/914400:.1f} x {slide_h/914400:.1f} inches")
issues_found = 0

for i, slide in enumerate(prs.slides):
    shapes = list(slide.shapes)
    slide_issues = []
    
    for shape in shapes:
        left = shape.left if shape.left is not None else 0
        top = shape.top if shape.top is not None else 0
        w = shape.width if shape.width is not None else 0
        h = shape.height if shape.height is not None else 0
        
        # Check bounds - beyond right edge
        if w > 0 and left + w > slide_w + 10000:  # small tolerance
            slide_issues.append(f"  ⚠️ RIGHT: '{shape.name}' extends beyond (right={Emu(left+w).inches:.2f}\", max={Emu(slide_w).inches:.2f}\")")
        
        # Check bounds - beyond bottom edge  
        if h > 0 and top + h > slide_h + 10000:
            slide_issues.append(f"  ⚠️ BOTTOM: '{shape.name}' extends beyond (bottom={Emu(top+h).inches:.2f}\", max={Emu(slide_h).inches:.2f}\")")
        
        # Check very small fonts
        if shape.has_text_frame:
            for para in shape.text_frame.paragraphs:
                for run in para.runs:
                    if run.font.size and run.font.size < Pt(5):
                        slide_issues.append(f"  ⚠️ TINY FONT ({run.font.size/12700:.0f}pt): '{shape.name}' text='{run.text[:40]}'")
    
    # Check overlaps between text-bearing shapes
    for j in range(len(shapes)):
        for k in range(j+1, len(shapes)):
            s1, s2 = shapes[j], shapes[k]
            l1, t1 = s1.left or 0, s1.top or 0
            r1, b1 = l1 + (s1.width or 0), t1 + (s1.height or 0)
            l2, t2 = s2.left or 0, s2.top or 0
            r2, b2 = l2 + (s2.width or 0), t2 + (s2.height or 0)
            
            if l1 < r2 and r1 > l2 and t1 < b2 and b1 > t2:
                # Only care if both have text content
                text1 = s1.text_frame.text.strip() if s1.has_text_frame else ""
                text2 = s2.text_frame.text.strip() if s2.has_text_frame else ""
                if text1 and text2 and len(text1) > 1 and len(text2) > 1:
                    # Calculate overlap area
                    ox1 = max(l1, l2)
                    ox2 = min(r1, r2)
                    oy1 = max(t1, t2)
                    oy2 = min(b1, b2)
                    overlap_area = (ox2 - ox1) * (oy2 - oy1)
                    s1_area = (r1-l1) * (b1-t1)
                    s2_area = (r2-l2) * (b2-t2)
                    min_area = min(s1_area, s2_area)
                    if min_area > 0 and overlap_area / min_area > 0.3:  # >30% overlap
                        slide_issues.append(f"  ⚠️ OVERLAP ({overlap_area/min_area*100:.0f}%): '{s1.name}'('{text1[:25]}') <-> '{s2.name}'('{text2[:25]}')")
    
    if slide_issues:
        print(f"\n=== Slide {i+1} ({len(slide_issues)} issues) ===")
        for issue in slide_issues:
            print(issue)
        issues_found += len(slide_issues)
    else:
        print(f"\n=== Slide {i+1}: ✅ OK ===")

print(f"\n=== QA Complete: {issues_found} issues found ===")
