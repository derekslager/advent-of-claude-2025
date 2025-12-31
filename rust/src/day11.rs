use std::collections::HashMap;
use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> HashMap<String, Vec<String>> {
    let content = fs::read_to_string(path).unwrap();
    let mut graph = HashMap::new();

    for line in content.lines() {
        if line.trim().is_empty() {
            continue;
        }
        let parts: Vec<&str> = line.split(':').collect();
        let source = parts[0].trim().to_string();
        let targets: Vec<String> = parts[1]
            .trim()
            .split_whitespace()
            .map(|s| s.to_string())
            .collect();
        graph.insert(source, targets);
    }

    graph
}

fn count_paths(
    graph: &HashMap<String, Vec<String>>,
    start: &str,
    end: &str,
    memo: &mut HashMap<String, i64>,
) -> i64 {
    if start == end {
        return 1;
    }
    if let Some(&count) = memo.get(start) {
        return count;
    }
    let count = match graph.get(start) {
        Some(neighbors) => neighbors
            .iter()
            .map(|n| count_paths(graph, n, end, memo))
            .sum(),
        None => 0,
    };
    memo.insert(start.to_string(), count);
    count
}

pub fn solve_part1(graph: &HashMap<String, Vec<String>>) -> i64 {
    let mut memo = HashMap::new();
    count_paths(graph, "you", "out", &mut memo)
}

pub fn solve_part2(graph: &HashMap<String, Vec<String>>) -> i64 {
    // Count paths from svr to out that visit both dac and fft
    // Two possible orderings: svr->dac->fft->out or svr->fft->dac->out

    let mut memo1 = HashMap::new();
    let svr_to_dac = count_paths(graph, "svr", "dac", &mut memo1);

    let mut memo2 = HashMap::new();
    let dac_to_fft = count_paths(graph, "dac", "fft", &mut memo2);

    let mut memo3 = HashMap::new();
    let fft_to_out = count_paths(graph, "fft", "out", &mut memo3);

    let path1 = svr_to_dac * dac_to_fft * fft_to_out;

    let mut memo4 = HashMap::new();
    let svr_to_fft = count_paths(graph, "svr", "fft", &mut memo4);

    let mut memo5 = HashMap::new();
    let fft_to_dac = count_paths(graph, "fft", "dac", &mut memo5);

    let mut memo6 = HashMap::new();
    let dac_to_out = count_paths(graph, "dac", "out", &mut memo6);

    let path2 = svr_to_fft * fft_to_dac * dac_to_out;

    path1 + path2
}
