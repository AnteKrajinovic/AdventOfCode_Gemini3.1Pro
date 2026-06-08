"""
Access Control System Operator - Multi-Tiered Robotic Interface Controller
==========================================================================

This module simulates the multi-robot sequential interfacing required to input
numeric passcodes into the Secure Area Door Keypad (SADK) within depressurized
and irradiated environments. The objective is to compute the minimum required
macro commands from the safe-zone operator's directional keypad to achieve
the target inputs on the SADK.

For security purposes, complexities for inputs are evaluated based on their
command lengths multiplied by the numeric components of their targets.
"""

import re
import logging
from dataclasses import dataclass
from typing import Dict, List, Tuple, Set
from functools import lru_cache
import sys

# Configure Enterprise Logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger("AccessControlController")


@dataclass(frozen=True)
class Coordinate:
    """Represents a 2D spatial coordinate on a keypad."""
    r: int
    c: int


class KeypadMap:
    """Defines the spatial mapping and safety constraints of a given keypad."""

    def __init__(self, layout: Dict[str, Coordinate], gap: Coordinate):
        self._layout = layout
        self._gap = gap

    def get_coordinate(self, key: str) -> Coordinate:
        """Retrieves the coordinate of a given key."""
        if key not in self._layout:
            raise KeyError(f"Invalid key target: {key}")
        return self._layout[key]

    def is_safe_path(self, start: Coordinate, sequence: str) -> bool:
        """
        Validates whether a given sequence of directional moves avoids the
        structural gap (panic zone) of the keypad.
        """
        curr_r, curr_c = start.r, start.c
        for move in sequence:
            if move == '^':
                curr_r -= 1
            elif move == 'v':
                curr_r += 1
            elif move == '<':
                curr_c -= 1
            elif move == '>':
                curr_c += 1

            if Coordinate(curr_r, curr_c) == self._gap:
                return False
        return True


# Static configuration of standard organizational keypads
NUMERIC_KEYPAD = KeypadMap(
    layout={
        '7': Coordinate(0, 0), '8': Coordinate(0, 1), '9': Coordinate(0, 2),
        '4': Coordinate(1, 0), '5': Coordinate(1, 1), '6': Coordinate(1, 2),
        '1': Coordinate(2, 0), '2': Coordinate(2, 1), '3': Coordinate(2, 2),
                               '0': Coordinate(3, 1), 'A': Coordinate(3, 2)
    },
    gap=Coordinate(3, 0)
)

DIRECTIONAL_KEYPAD = KeypadMap(
    layout={
        '^': Coordinate(0, 1), 'A': Coordinate(0, 2),
        '<': Coordinate(1, 0), 'v': Coordinate(1, 1), '>': Coordinate(1, 2)
    },
    gap=Coordinate(0, 0)
)


class PathingEngine:
    """Core computational engine for resolving the optimal sequence paths."""

    @staticmethod
    def get_possible_paths(start_coord: Coordinate, end_coord: Coordinate, keypad: KeypadMap) -> List[str]:
        """
        Generates all permutations of shortest path vectors between two points on a keypad,
        filtering out any paths that cross the structural gap.
        """
        dr = end_coord.r - start_coord.r
        dc = end_coord.c - start_coord.c

        moves = []
        if dr > 0:
            moves.extend(['v'] * dr)
        elif dr < 0:
            moves.extend(['^'] * -dr)

        if dc > 0:
            moves.extend(['>'] * dc)
        elif dc < 0:
            moves.extend(['<'] * -dc)

        # Generate unique permutations of the moves
        import itertools
        unique_permutations = set(itertools.permutations(moves))

        valid_paths = []
        for perm in unique_permutations:
            seq = "".join(perm)
            if keypad.is_safe_path(start_coord, seq):
                valid_paths.append(seq + "A")  # 'A' executes the key press

        # If start and end are the same, the sequence is just 'A'
        if not valid_paths:
            return ["A"]

        return valid_paths

    @staticmethod
    @lru_cache(maxsize=None)
    def compute_minimum_sequence_cost(target_sequence: str, depth: int, is_numeric_layer: bool = False) -> int:
        """
        Recursively calculates the minimum cost (button presses on the root operator's pad) 
        required to input a specific sequence deeply translated through 'depth' robots.

        Uses memoization to ensure highly scalable runtime performance.
        """
        if depth == 0:
            # Reached root operator layer, the cost is literally the length of the string to type
            return len(target_sequence)

        keypad = NUMERIC_KEYPAD if is_numeric_layer else DIRECTIONAL_KEYPAD
        current_pointer = keypad.get_coordinate('A')

        total_cost = 0

        for char in target_sequence:
            next_pointer = keypad.get_coordinate(char)
            possible_sub_paths = PathingEngine.get_possible_paths(
                current_pointer, next_pointer, keypad)

            # Find the path that results in minimum cascade cost up the chain
            min_sub_cost = min(
                PathingEngine.compute_minimum_sequence_cost(
                    path, depth - 1, is_numeric_layer=False)
                for path in possible_sub_paths
            )

            total_cost += min_sub_cost
            current_pointer = next_pointer

        return total_cost


class AccessControlAuditor:
    """Audits and evaluates key code combinations per organizational protocols."""

    # Operator + 2 Intermediate Robots = depth 3 when querying numeric layer
    ROBOT_CHAIN_LENGTH = 3

    @staticmethod
    def extract_numeric_value(code: str) -> int:
        """Securely extracts the integer weight of a facility passcode."""
        match = re.search(r'\d+', code)
        if match:
            return int(match.group())
        logger.warning(
            f"Failed to extract numeric component from code: {code}")
        return 0

    @classmethod
    def evaluate_passcodes(cls, passcodes: List[str]) -> int:
        """
        Calculates the aggregate complexity score of a batch of passcodes to log
        a validation metric for incident management.
        """
        total_system_complexity = 0

        for code in passcodes:
            code = code.strip()
            if not code:
                continue

            try:
                min_length = PathingEngine.compute_minimum_sequence_cost(
                    target_sequence=code,
                    depth=cls.ROBOT_CHAIN_LENGTH,
                    is_numeric_layer=True
                )
                numeric_value = cls.extract_numeric_value(code)
                complexity = min_length * numeric_value

                logger.debug(
                    f"Code: {code} | Min Length: {min_length} | Weight: {numeric_value} | Complexity: {complexity}")
                total_system_complexity += complexity

            except Exception as e:
                logger.error(
                    f"Critical failure while processing code '{code}'. Error: {e}")
                sys.exit(1)

        return total_system_complexity


def main():
    target_passcodes = [
        "382A",
        "176A",
        "463A",
        "083A",
        "789A"
    ]

    logger.info("Initializing remote linkage to robotic endpoints...")
    logger.info(f"Targeting batch of {len(target_passcodes)} passcodes.")

    total_complexity = AccessControlAuditor.evaluate_passcodes(
        target_passcodes)

    logger.info("=== AUDIT SUCCESS ===")
    logger.info(
        f"Total calculated complexity aggregation framework result: {total_complexity}")


if __name__ == "__main__":
    main()
