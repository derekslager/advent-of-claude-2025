use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> Vec<String> {
    fs::read_to_string(path)
        .unwrap()
        .lines()
        .filter(|l| !l.is_empty())
        .map(|l| l.to_string())
        .collect()
}

fn parse_problems(lines: &[String]) -> Vec<Vec<String>> {
    if lines.is_empty() {
        return vec![];
    }

    let width = lines.iter().map(|l| l.len()).max().unwrap_or(0);
    let padded: Vec<String> = lines.iter().map(|l| format!("{:width$}", l, width = width)).collect();

    let mut problems = vec![];
    let mut col = 0;
    while col < width {
        while col < width && padded.iter().all(|l| l.chars().nth(col) == Some(' ')) {
            col += 1;
        }
        if col >= width {
            break;
        }

        let start_col = col;
        while col < width && !padded.iter().all(|l| l.chars().nth(col) == Some(' ')) {
            col += 1;
        }

        let problem_lines: Vec<String> = padded
            .iter()
            .map(|l| l.chars().skip(start_col).take(col - start_col).collect())
            .collect();
        if !problem_lines.is_empty() {
            problems.push(problem_lines);
        }
    }
    problems
}

fn solve_problem_part1(problem_lines: &[String]) -> u64 {
    let mut numbers = vec![];
    let mut operator = None;

    for line in problem_lines {
        let stripped = line.trim();
        if stripped == "+" || stripped == "*" {
            operator = Some(stripped.chars().next().unwrap());
        } else if !stripped.is_empty() {
            let num_str: String = stripped.chars().filter(|c| c.is_ascii_digit()).collect();
            if !num_str.is_empty() {
                numbers.push(num_str.parse::<u64>().unwrap());
            }
        }
    }

    if numbers.is_empty() || operator.is_none() {
        return 0;
    }

    match operator.unwrap() {
        '+' => numbers.iter().sum(),
        '*' => numbers.iter().product(),
        _ => 0,
    }
}

fn solve_problem_part2(problem_lines: &[String]) -> u64 {
    if problem_lines.is_empty() {
        return 0;
    }

    let width = problem_lines[0].len();
    let num_rows = problem_lines.len() - 1;
    let mut operator = problem_lines.last().unwrap().trim().chars().next();

    if operator != Some('+') && operator != Some('*') {
        for line in problem_lines {
            for c in line.chars() {
                if c == '+' || c == '*' {
                    operator = Some(c);
                    break;
                }
            }
            if operator == Some('+') || operator == Some('*') {
                break;
            }
        }
    }

    let mut numbers = vec![];
    for col in (0..width).rev() {
        let mut num_str = String::new();
        for row in 0..num_rows {
            if let Some(ch) = problem_lines[row].chars().nth(col) {
                if ch.is_ascii_digit() {
                    num_str.push(ch);
                }
            }
        }
        if !num_str.is_empty() {
            numbers.push(num_str.parse::<u64>().unwrap());
        }
    }

    if numbers.is_empty() || (operator != Some('+') && operator != Some('*')) {
        return 0;
    }

    match operator.unwrap() {
        '+' => numbers.iter().sum(),
        '*' => numbers.iter().product(),
        _ => 0,
    }
}

pub fn solve_part1(lines: &[String]) -> u64 {
    parse_problems(lines)
        .iter()
        .map(|p| solve_problem_part1(p))
        .sum()
}

pub fn solve_part2(lines: &[String]) -> u64 {
    parse_problems(lines)
        .iter()
        .map(|p| solve_problem_part2(p))
        .sum()
}
