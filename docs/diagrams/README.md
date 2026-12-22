# TrackFlow Diagrams

This directory contains the diagrams maintained in the TrackFlow SimFusion project.

## Directory structure

- `source/` — JSON snapshots of the diagram objects and their properties as read from SimFusion. These preserve the structured diagram content for reference and possible reconstruction; they are **not** original Mermaid or PlantUML source files.
- `exports/svg/` — standalone SVG renderings exported from SimFusion. These are suitable for viewing, documentation and embedding.

## Export notes

The SVG files are rendered exports. If a diagram is changed in SimFusion, re-export its SVG and refresh the corresponding JSON snapshot here so the repository copy stays in sync.

The exports in this folder were taken from the TrackFlow SimFusion project. The SimFusion diagrams themselves remain in SimFusion; this repository folder is a documentation/source snapshot and export archive.
