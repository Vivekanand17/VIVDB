import { motion } from "framer-motion";
import { Github, Linkedin, Rocket } from "lucide-react";
import vivekImg from "../assets/Vivek.png";

export default function AboutUs() {
  const team = [
    {
      name: "Vivekanand Garande",
      role: "Lead Full Stack AI Developer",
      img: vivekImg,
      github: "https://github.com/Vivekanand17",
      linkedin: "https://www.linkedin.com/in/vivekanand-garande-646255370/",
      desc: "Architected and developed the complete AI-powered database platform, including React frontend, Spring Boot backend, AI-driven Natural Language to SQL engine, database schema generation, ER diagram visualization, secure API integration, Dockerized deployment, and full-stack system architecture.",
    },
  ];

  return (
    <section id="about" className="py-24 relative">
      <div className="max-w-6xl mx-auto px-6">

        {/* Title */}
        <motion.h1
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
          className="text-4xl md:text-6xl font-extrabold tracking-tight leading-tight text-center"
        >
          About <span className="grad-text">Me</span>
        </motion.h1>

        {/* Mission Box */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.7 }}
          className="
            mt-12 p-8 rounded-3xl backdrop-blur-xl
            bg-white/20 dark:bg-gray-800/30
            border border-white/30 dark:border-gray-700/40
            shadow-lg shadow-indigo-500/10
          "
        >
          <div className="flex items-center gap-3 mb-4">
            <Rocket className="w-7 h-7 text-indigo-500 drop-shadow" />
            <h3 className="text-2xl font-semibold grad-text">My Mission</h3>
          </div>

          <p className="text-slate-700 dark:text-slate-300 text-lg leading-relaxed">
            My mission is simple — make databases accessible to everyone. I
            convert natural language into production-ready SQL, ER diagrams,
            and full database schemas instantly using AI-driven automation.
          </p>
        </motion.div>

        {/* Profile Card */}
        <div className="mt-20 flex justify-center">
          {team.map((m, index) => (
            <motion.div
              key={index}
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ duration: 0.5, delay: index * 0.15 }}
              className="
                p-8 rounded-3xl backdrop-blur-xl max-w-md w-full
                bg-white/20 dark:bg-gray-800/30
                border border-white/30 dark:border-gray-700/40
                shadow-xl hover:shadow-2xl
                hover:scale-[1.02] transition-all duration-300
              "
            >
              <div className="w-32 h-32 mx-auto rounded-full overflow-hidden shadow-lg shadow-indigo-600/20">
                <img
                  src={m.img}
                  alt={m.name}
                  className="object-cover w-full h-full"
                />
              </div>

              <h3 className="mt-5 text-xl font-semibold text-center grad-text">
                {m.name}
              </h3>

              <p className="text-center text-sm text-indigo-400 font-medium mt-1">
                {m.role}
              </p>

              <p className="mt-3 text-sm text-center text-slate-700 dark:text-slate-300 leading-relaxed">
                {m.desc}
              </p>

              <div className="mt-5 flex justify-center gap-4">
                <a
                  href={m.linkedin}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-2 rounded-full bg-indigo-600 hover:bg-indigo-700 text-white transition"
                >
                  <Linkedin className="w-5 h-5" />
                </a>

                <a
                  href={m.github}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-2 rounded-full bg-black hover:bg-gray-900 text-white transition"
                >
                  <Github className="w-5 h-5" />
                </a>
              </div>
            </motion.div>
          ))}
        </div>

      </div>
    </section>
  );
}