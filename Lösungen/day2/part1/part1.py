def is_safe(report):
    # Calculate the differences between adjacent levels
    diffs = [report[i+1] - report[i] for i in range(len(report)-1)]
    
    # Check if the levels are all strictly increasing or all strictly decreasing
    is_increasing = all(d > 0 for d in diffs)
    is_decreasing = all(d < 0 for d in diffs)
    
    # Check if any two adjacent levels differ by at least 1 and at most 3
    valid_diffs = all(1 <= abs(d) <= 3 for d in diffs)
    
    # A report is safe if it's either all increasing or all decreasing, AND differences are valid
    return (is_increasing or is_decreasing) and valid_diffs

def main():
    safe_count = 0
    
    # Read the input data from a file
    with open("input.txt", "r") as file:
        for line in file:
            line = line.strip()
            if not line:
                continue
            
            # Parse the line into a list of integers
            levels = list(map(int, line.split()))
            
            if is_safe(levels):
                safe_count += 1
                
    print(f"Number of safe reports: {safe_count}")

if __name__ == "__main__":
    main()