package com.ub.sololearn;

final class BigProjects {
    static final class Block {
        final String prompt, template, right, wrong;
        Block(String prompt, String template, String right, String wrong) {
            if (!template.contains("{{}}") || right.equals(wrong)) throw new IllegalArgumentException("Invalid block");
            this.prompt=prompt; this.template=template; this.right=right; this.wrong=wrong;
        }
        String filled() { return template.replace("{{}}",right); }
        String blank() { return template.replace("{{}}","____"); }
    }

    static final class Project {
        final String id, module, title, filename, goal;
        final Block[] blocks;
        Project(String id, String module, String title, String filename, String goal, Block[] blocks) {
            this.id=id; this.module=module; this.title=title; this.filename=filename; this.goal=goal; this.blocks=blocks;
        }
        String repoName() { return "ub-practice-" + id; }
        String source(int count) {
            StringBuilder out=new StringBuilder();
            for (int i=0; i<Math.min(count,blocks.length); i++) out.append(blocks[i].filled()).append("\n");
            return out.toString();
        }
        int lines(int count) {
            int n=0;
            for (String line:source(count).split("\n")) if (!line.trim().isEmpty()) n++;
            return n;
        }
        String startKey() { return "big_started:" + id; }
        String countKey() { return "big_count:" + id; }
        String uploadedKey() { return "big_uploaded:" + id; }
    }

    // Add each module's independently authored, buildable program here.
    static final Project[] PROJECTS = catalogue();
    private static Project[] catalogue() {
        Project[] practice=PracticePdp.create();
        Project[] projects=new Project[practice.length+1];
        projects[0]=CapstonePdp.create(); // Keep the existing capstone index and repository.
        System.arraycopy(practice,0,projects,1,practice.length);
        return projects;
    }
    private BigProjects() {}
}
